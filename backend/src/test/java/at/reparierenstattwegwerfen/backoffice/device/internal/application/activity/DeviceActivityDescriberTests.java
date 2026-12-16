package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.Price;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceActivityDescriberTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceBatteryStatusRepository batteryStatusRepository = mock(DeviceBatteryStatusRepository.class);

	private final DeviceActivityDescriber describer = new DeviceActivityDescriber(null, batteryStatusRepository, null,
		null, null, null, null, null, null, null, null, null);

	@Test
	void describesCreationWithDeviceId() {
		assertThat(describer.describeCreation(42)).isEqualTo("#42");
	}

	@Test
	void describesBatteryHealthWithPlaceholders() {
		DeviceBatteryHealthChanged both = DeviceBatteryHealthChanged.builder()
			.actor(ACTOR).deviceId(1).maximumCapacity(91).cycleCount(120).build();
		DeviceBatteryHealthChanged none = DeviceBatteryHealthChanged.builder()
			.actor(ACTOR).deviceId(1).build();

		assertThat(describer.describe(both)).isEqualTo("91 % / 120 cycles");
		assertThat(describer.describe(none)).isEqualTo("- % / - cycles");
	}

	@Test
	void describesBatteryStatusOrPlaceholder() {
		DeviceBatteryStatus status = DeviceBatteryStatus.reconstitute().id(2).name("Service empfohlen").build();
		when(batteryStatusRepository.getById(2)).thenReturn(status);

		DeviceBatteryStatusChanged set = DeviceBatteryStatusChanged.builder()
			.actor(ACTOR).deviceId(1).newBatteryStatusId(2).build();
		DeviceBatteryStatusChanged cleared = DeviceBatteryStatusChanged.builder()
			.actor(ACTOR).deviceId(1).build();

		assertThat(describer.describe(set)).isEqualTo("Service empfohlen");
		assertThat(describer.describe(cleared)).isEqualTo("-");
	}

	@Test
	void formatsDatesAsDayMonthYear() {
		DeviceBuyingDateChanged event = DeviceBuyingDateChanged.builder()
			.actor(ACTOR).deviceId(1).buyingDate(LocalDate.of(2026, 3, 5)).build();

		assertThat(describer.describe(event)).isEqualTo("05.03.2026");
	}

	@Test
	void describesAccessoriesWithJaNein() {
		DeviceAccessoriesChanged event = DeviceAccessoriesChanged.builder()
			.actor(ACTOR).deviceId(1).charger(true).chargingCable(false).build();

		assertThat(describer.describe(event)).isEqualTo("Ladegerät: Ja, Ladekabel: Nein, OVP: Nein");
	}

	@Test
	void describesSellingPriceAsEuro() {
		DeviceSellingPriceChanged event = DeviceSellingPriceChanged.builder()
			.actor(ACTOR).deviceId(1).sellingPrice(BigDecimal.valueOf(1234.5)).build();

		assertThat(describer.describe(event)).isEqualTo(new Price(BigDecimal.valueOf(1234.5)).formatAsEuro());
	}

	@Test
	void describesDeletedSparePartWithNameAndPrice() {
		DeviceSparePartDeleted event = DeviceSparePartDeleted.builder()
			.actor(ACTOR).deviceId(1).oldDeviceSparePartId(3)
			.oldDeviceSparePartName("Display").oldDeviceSparePartPriceNetto(BigDecimal.valueOf(50.0)).build();

		assertThat(describer.describe(event)).isEqualTo("Display / " + new Price(BigDecimal.valueOf(50.0)).formatAsEuro());
	}

	@Test
	void describesInvoiceNumber() {
		DeviceSellingInvoiceNumberAssigned event = DeviceSellingInvoiceNumberAssigned.builder()
			.actor(ACTOR).deviceId(1).invoiceNumber(2026001).build();

		assertThat(describer.describe(event)).isEqualTo("2026001");
	}
}