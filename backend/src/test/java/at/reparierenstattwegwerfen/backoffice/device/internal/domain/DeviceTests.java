package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDetailsChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode.NOT_REPLACED;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private static DeviceStatus status(DeviceStatusCode code) {
		return DeviceStatus.reconstitute().id(code.ordinal() + 1).code(code).build();
	}

	private static Device device() {
		return Device.reconstitute()
			.id(7)
			.status(status(CREATED))
			.reportedDefect("display")
			.build();
	}

	private static DeviceRegistration.DeviceRegistrationBuilder registration() {
		return DeviceRegistration.builder()
			.actor(ACTOR)
			.modelId(3)
			.buyingDate(LocalDate.of(2026, 1, 2))
			.url("http://example.org")
			.createdStatus(status(CREATED))
			.hardwareConfig(HardwareConfig.none())
			.batteryHealth(new BatteryHealth(null, null))
			.purchasePrice(Money.of(100.0))
			.reportedDefect("defect")
			.sellerBusinessPartnerId(9);
	}

	@Test
	void registerRecordsEventsInOriginalOrderWithPersistedId() {
		Device device = Device.register(registration().build());

		List<DomainEvent> events = device.pullDomainEvents(42);

		assertThat(events).hasSize(4);
		assertThat(events.get(0)).isInstanceOf(DeviceCreated.class);
		assertThat(events.get(1)).isInstanceOf(DeviceBuyingDateChanged.class);
		assertThat(events.get(2)).isInstanceOf(DeviceReportedDefectChanged.class);
		assertThat(((DeviceCreated) events.get(0)).getDeviceId()).isEqualTo(42);
		assertThat(device.pullDomainEvents(42)).isEmpty();
	}

	@Test
	void registerWithBatteryHealthRecordsBatteryEvents() {
		DeviceBatteryStatus batteryStatus = DeviceBatteryStatus.reconstitute().id(1).code(NOT_REPLACED).build();

		Device device = Device.register(registration()
			.batteryHealth(new BatteryHealth(90, 100))
			.batteryStatus(batteryStatus)
			.serialNumber("SN")
			.build());

		assertThat(device.getBatteryStatusId()).isEqualTo(1);
		assertThat(device.pullDomainEvents(1)).hasSize(7);
	}

	@Test
	void changeStatusOnlyWhenDifferentAndPicksSpecificEvent() {
		Device device = device();

		assertThat(device.changeStatus(status(CREATED), ACTOR)).isFalse();
		assertThat(device.pullDomainEvents()).isEmpty();

		assertThat(device.changeStatus(status(SOLD), ACTOR)).isTrue();
		List<DomainEvent> events = device.pullDomainEvents();
		assertThat(events).singleElement().isInstanceOf(DeviceSold.class);
		DeviceStatusChanged changed = (DeviceStatusChanged) events.get(0);
		assertThat(changed.getOldStatusId()).isEqualTo(CREATED.ordinal() + 1);
		assertThat(changed.getNewStatusId()).isEqualTo(SOLD.ordinal() + 1);
		assertThat(device.getStatusDate()).isEqualTo(changed.getOccurredAt());
	}

	@Test
	void unknownStatusIdProducesGenericStatusChangedEvent() {
		Device device = device();

		device.changeStatus(status(ARCHIVED), ACTOR);

		assertThat(device.pullDomainEvents().get(0).getClass()).isEqualTo(DeviceStatusChanged.class);
	}

	@Test
	void archiveUsesSystemActor() {
		Device device = device();

		device.archive(status(ARCHIVED));

		DeviceStatusChanged event = (DeviceStatusChanged) device.pullDomainEvents().get(0);
		assertThat(event.getActor().isSystem()).isTrue();
		assertThat(device.hasStatus(ARCHIVED.ordinal() + 1)).isTrue();
	}

	@Test
	void changeSerialNumberReturnsTrueOnlyWhenDifferent() {
		Device device = Device.reconstitute().id(1).serialNumber("A").build();

		assertThat(device.changeSerialNumber("A", ACTOR)).isFalse();
		assertThat(device.changeSerialNumber("B", ACTOR)).isTrue();
		assertThat(device.getSerialNumber()).isEqualTo("B");
		assertThat(device.pullDomainEvents()).hasSize(1);
	}

	@Test
	void changingCorrectedDefectFromUnknownPublishesNotConfirmedAndCorrectedChanged() {
		Device device = device();

		assertThat(device.updateDefects("display", "water", ACTOR)).isTrue();

		List<DomainEvent> events = device.pullDomainEvents();
		assertThat(events).hasSize(2);
		assertThat(events.get(0)).isInstanceOf(DeviceReportedDefectNotConfirmed.class);
		assertThat(events.get(1)).isInstanceOf(DeviceCorrectedDefectChanged.class);
		assertThat(device.getDefectConfirmation()).isEqualTo(DefectConfirmation.NOT_CONFIRMED);
		assertThat(device.getCorrectedDefect()).isEqualTo("water");
	}

	@Test
	void clearingCorrectedDefectConfirmsReportedDefectAndPublishesConfirmedFirst() {
		Device device = Device.reconstitute()
			.id(1)
			.reportedDefect("display")
			.correctedDefect("water")
			.defectConfirmation(DefectConfirmation.NOT_CONFIRMED)
			.build();

		assertThat(device.updateDefects("screen", "", ACTOR)).isTrue();

		List<DomainEvent> events = device.pullDomainEvents();
		assertThat(events).hasSize(2);
		assertThat(events.get(0)).isInstanceOf(DeviceReportedDefectConfirmed.class);
		assertThat(events.get(1)).isInstanceOf(DeviceReportedDefectChanged.class);
		assertThat(device.getDefectConfirmation()).isEqualTo(DefectConfirmation.CONFIRMED);
		assertThat(device.getCorrectedDefect()).isNull();
	}

	@Test
	void updateDefectsWithoutChangesReturnsFalse() {
		Device device = device();

		assertThat(device.updateDefects("display", null, ACTOR)).isFalse();
		assertThat(device.pullDomainEvents()).isEmpty();
	}

	@Test
	void confirmingReportedDefectClearsCorrectedDefect() {
		Device device = Device.reconstitute().id(1).correctedDefect("display").build();

		device.confirmReportedDefect(ACTOR);

		assertThat(device.getDefectConfirmation()).isEqualTo(DefectConfirmation.CONFIRMED);
		assertThat(device.getCorrectedDefect()).isNull();
	}

	@Test
	void updateBatteryHealthRecordsStatusChangeOnlyWhenOutdated() {
		DeviceBatteryStatus derived = DeviceBatteryStatus.reconstitute().id(1).code(NOT_REPLACED).build();
		Device device = device();
		BatteryHealth health = new BatteryHealth(90, 100);

		assertThat(device.updateBatteryHealth(health, derived, ACTOR)).isTrue();
		assertThat(device.pullDomainEvents()).hasSize(2);
		assertThat(device.getBatteryStatusId()).isEqualTo(1);
	}

	@Test
	void changeSellingDetailsFromEmptyRecordsDateAndPriceAndDetailsEvents() {
		Device device = device();

		boolean changed = device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of(150.0), ACTOR);

		assertThat(changed).isTrue();
		assertThat(device.getSellingDate()).isEqualTo(LocalDate.of(2026, 5, 5));
		assertThat(device.getSellingPrice()).isEqualTo(Money.of(150.0));
		assertThat(device.pullDomainEvents()).extracting(DomainEvent::getClass).containsExactly(
			DeviceSellingDateChanged.class, DeviceSellingPriceChanged.class, DeviceSellingDetailsChanged.class);
	}

	@Test
	void changeSellingDetailsOnlyRecordsWhatChanged() {
		Device device = device();
		device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of(150.0), ACTOR);
		device.pullDomainEvents();

		boolean changed = device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of(160.0), ACTOR);

		assertThat(changed).isTrue();
		assertThat(device.pullDomainEvents()).extracting(DomainEvent::getClass)
			.containsExactly(DeviceSellingPriceChanged.class, DeviceSellingDetailsChanged.class);

		device.changeSellingDetails(LocalDate.of(2026, 6, 1), Money.of(160.0), ACTOR);

		assertThat(device.pullDomainEvents()).extracting(DomainEvent::getClass)
			.containsExactly(DeviceSellingDateChanged.class, DeviceSellingDetailsChanged.class);
	}

	@Test
	void changeSellingDetailsWithSameValuesRecordsNothing() {
		Device device = device();
		device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of(150.0), ACTOR);
		device.pullDomainEvents();

		boolean changed = device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of(150.0), ACTOR);

		assertThat(changed).isFalse();
		assertThat(device.pullDomainEvents()).isEmpty();
	}

	@Test
	void assignInvoiceNumberOnlyOnce() {
		Device device = device();

		assertThat(device.assignInvoiceNumber(5)).isTrue();
		assertThat(device.assignInvoiceNumber(6)).isFalse();
		assertThat(device.getInvoiceNumber()).isEqualTo(5);
		assertThat(device.pullDomainEvents()).singleElement().isInstanceOf(DeviceSellingInvoiceNumberAssigned.class);
	}

	@Test
	void removeBuyerPublishesEventEvenWithoutBuyer() {
		Device device = device();

		device.removeBuyer(ACTOR);

		assertThat(device.getBuyerBusinessPartnerId()).isNull();
		assertThat(device.pullDomainEvents()).hasSize(1);
	}

	@Test
	void changeHardwareRecordsOneEventPerChangedPart() {
		Device device = device();

		assertThat(device.changeHardware(new HardwareConfig(1, 2, 3, 4), ACTOR)).isTrue();
		assertThat(device.pullDomainEvents()).hasSize(4);
		assertThat(device.changeHardware(new HardwareConfig(1, 2, 3, 4), ACTOR)).isFalse();
	}

	@Test
	void registerRejectsMissingRequiredData() {
		assertThatThrownBy(() -> Device.register(registration().modelId(null).build()))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> Device.register(registration().reportedDefect(null).build()))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> Device.register(registration().purchasePrice(null).build()))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> Device.register(registration().createdStatus(null).build()))
			.isInstanceOf(NullPointerException.class);
	}

	@Test
	void registerRejectsNegativePurchasePrice() {
		assertThatThrownBy(() -> Device.register(registration().purchasePrice(Money.of(-1.0)).build()))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void changeSellingDetailsRejectsNegativePrice() {
		Device device = device();

		assertThatThrownBy(() -> device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of(-5.0), ACTOR))
			.isInstanceOf(IllegalArgumentException.class);
		assertThat(device.pullDomainEvents()).isEmpty();
	}

	@Test
	void updateDefectsRejectsMissingReportedDefect() {
		assertThatThrownBy(() -> device().updateDefects(null, null, ACTOR)).isInstanceOf(NullPointerException.class);
	}
}