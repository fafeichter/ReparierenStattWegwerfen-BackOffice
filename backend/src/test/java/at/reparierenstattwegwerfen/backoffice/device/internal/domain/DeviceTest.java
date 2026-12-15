package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceTest {

	@Test
	void changeSerialNumberReturnsTrueOnlyWhenDifferent() {
		Device device = new Device();
		device.setSerialNumber("A");

		assertThat(device.changeSerialNumber("A")).isFalse();
		assertThat(device.changeSerialNumber("B")).isTrue();
		assertThat(device.getSerialNumber()).isEqualTo("B");
	}

	@Test
	void changingCorrectedDefectResetsConfirmation() {
		Device device = new Device();
		device.setReportedDefectConfirmed(true);

		assertThat(device.changeCorrectedDefect("display")).isTrue();
		assertThat(device.getReportedDefectConfirmed()).isFalse();
		assertThat(device.changeCorrectedDefect("display")).isFalse();
	}

	@Test
	void confirmingReportedDefectClearsCorrectedDefect() {
		Device device = new Device();
		device.setCorrectedDefect("display");

		device.confirmReportedDefect();

		assertThat(device.getReportedDefectConfirmed()).isTrue();
		assertThat(device.getCorrectedDefect()).isNull();
	}

	@Test
	void reportedDefectConfirmedOrUnknown() {
		Device device = new Device();
		assertThat(device.isReportedDefectConfirmedOrUnknown()).isTrue();
		device.setReportedDefectConfirmed(false);
		assertThat(device.isReportedDefectConfirmedOrUnknown()).isFalse();
		device.setReportedDefectConfirmed(true);
		assertThat(device.isReportedDefectConfirmedOrUnknown()).isTrue();
	}

	@Test
	void changeBatteryHealthDetectsChange() {
		Device device = new Device();
		BatteryHealth health = new BatteryHealth(90, 100);

		assertThat(device.changeBatteryHealth(health)).isTrue();
		assertThat(device.changeBatteryHealth(health)).isFalse();
		assertThat(device.getBatteryMaximumCapacity()).isEqualTo(90);
		assertThat(device.getBatteryCycleCount()).isEqualTo(100);
	}

	@Test
	void batteryStatusOutdatedComparesDerivedStatusWithCurrent() {
		Device device = new Device();
		BatteryHealth good = new BatteryHealth(90, 100);

		assertThat(device.isBatteryStatusOutdated(good)).isTrue();

		DeviceBatteryStatus status = new DeviceBatteryStatus();
		status.setId(1);
		device.setBatteryStatus(status);

		assertThat(device.isBatteryStatusOutdated(good)).isFalse();
		assertThat(device.isBatteryStatusOutdated(new BatteryHealth(null, null))).isTrue();
	}

	@Test
	void changeHardwareReportsEachChange() {
		Device device = new Device();
		device.setModelStorageId(1);

		HardwareChange change = device.changeHardware(null, null, 2, null);

		assertThat(change.isStorageChanged()).isTrue();
		assertThat(change.isAppleSiliconChanged()).isFalse();
		assertThat(change.isUnifiedMemoryChanged()).isFalse();
		assertThat(change.isColorChanged()).isFalse();
		assertThat(change.isAnyChanged()).isTrue();
		assertThat(device.getModelStorageId()).isEqualTo(2);
		assertThat(device.changeHardware(null, null, 2, null).isAnyChanged()).isFalse();
	}

	@Test
	void changeSellingAccessoriesReturnsTrueOnlyWhenDifferent() {
		Device device = new Device();

		assertThat(device.changeSellingAccessories(true, false, true)).isTrue();
		assertThat(device.changeSellingAccessories(true, false, true)).isFalse();
		assertThat(device.changeSellingAccessories(true, true, true)).isTrue();
	}

	@Test
	void invoiceNumberPresence() {
		Device device = new Device();
		assertThat(device.hasInvoiceNumber()).isFalse();
		device.setInvoiceNumber(5);
		assertThat(device.hasInvoiceNumber()).isTrue();
	}
}