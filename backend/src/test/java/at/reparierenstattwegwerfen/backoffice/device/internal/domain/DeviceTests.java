package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceSerialNumberChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AdUrl;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode.NOT_REPLACED;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode.REPLACED_DEFECTIVE;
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
			.modelId(new ModelId(3))
			.buyingDate(LocalDate.of(2026, 1, 2))
			.url(AdUrl.of("https://www.willhaben.at/iad/kaufen-und-verkaufen/d/macbook-1"))
			.createdStatus(status(CREATED))
			.hardwareConfig(HardwareConfig.none())
			.batteryHealth(new BatteryHealth(null, null))
			.purchasePrice(Money.of("100.0"))
			.reportedDefect("defect")
			.sellerBusinessPartnerId(new BusinessPartnerId(9));
	}

	private static DeviceGrade grade(int id) {
		return DeviceGrade.reconstitute().id(id).tier("A").description("Good").sortOrder(id).build();
	}

	private static DeviceBatteryStatus batteryStatus(int id, DeviceBatteryStatusCode code) {
		return DeviceBatteryStatus.reconstitute().id(id).code(code).build();
	}

	private static Class<?> eventClassAfterChangingTo(DeviceStatusCode code) {
		Device device = Device.reconstitute().id(7).status(status(SELLER_CHANGED_MIND)).build();

		device.changeStatus(status(code), ACTOR);

		return device.pullDomainEvents().get(0).getClass();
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
			.serialNumber(SerialNumber.of("C02XK1JHJG5J"))
			.build());

		assertThat(device.hasBatteryStatus(1)).isTrue();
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
		Device device = Device.reconstitute().id(1).serialNumber(SerialNumber.of("AAAAAAAAAA")).build();

		assertThat(device.changeSerialNumber(SerialNumber.of("aaaaaaaaaa"), ACTOR)).isFalse();
		assertThat(device.changeSerialNumber(SerialNumber.of("BBBBBBBBBB"), ACTOR)).isTrue();
		assertThat(device.getSerialNumber()).isEqualTo(SerialNumber.of("BBBBBBBBBB"));
		assertThat(device.pullDomainEvents()).singleElement()
			.isInstanceOfSatisfying(DeviceSerialNumberChanged.class,
				event -> assertThat(event.getSerialNumber()).isEqualTo("BBBBBBBBBB"));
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
	void clearingCorrectedDefectConfirmsReportedDefectInTheOrderTheFactsHappen() {
		Device device = Device.reconstitute()
			.id(1)
			.reportedDefect("display")
			.correctedDefect("water")
			.defectConfirmation(DefectConfirmation.NOT_CONFIRMED)
			.build();

		assertThat(device.updateDefects("screen", "", ACTOR)).isTrue();

		List<DomainEvent> events = device.pullDomainEvents();
		assertThat(events).hasSize(2);
		assertThat(events.get(0)).isInstanceOf(DeviceReportedDefectChanged.class);
		assertThat(events.get(1)).isInstanceOf(DeviceReportedDefectConfirmed.class);
		assertThat(device.getDefectConfirmation()).isEqualTo(DefectConfirmation.CONFIRMED);
		assertThat(device.getCorrectedDefect()).isNull();
	}

	@Test
	void clearingCorrectedDefectNeverPublishesNotConfirmedAndConfirmedTogether() {
		Device device = Device.reconstitute()
			.id(1)
			.reportedDefect("display")
			.correctedDefect("water")
			.defectConfirmation(DefectConfirmation.UNKNOWN)
			.build();

		assertThat(device.updateDefects("display", null, ACTOR)).isTrue();

		assertThat(device.pullDomainEvents()).singleElement().isInstanceOf(DeviceReportedDefectConfirmed.class);
	}

	@Test
	void changingTheCorrectedDefectAgainOnlyPublishesCorrectedChanged() {
		Device device = Device.reconstitute()
			.id(1)
			.reportedDefect("display")
			.correctedDefect("water")
			.defectConfirmation(DefectConfirmation.NOT_CONFIRMED)
			.build();

		assertThat(device.updateDefects("display", "keyboard", ACTOR)).isTrue();

		assertThat(device.pullDomainEvents()).singleElement().isInstanceOf(DeviceCorrectedDefectChanged.class);
		assertThat(device.getCorrectedDefect()).isEqualTo("keyboard");
	}

	@Test
	void blankCorrectedDefectWithoutPreviousCorrectionIsNoChange() {
		Device device = device();

		assertThat(device.updateDefects("display", "  ", ACTOR)).isFalse();
		assertThat(device.pullDomainEvents()).isEmpty();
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
		assertThat(device.hasBatteryStatus(1)).isTrue();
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
	void changeSellingDetailsFromEmptyRecordsDateAndPriceAndDetailsEvents() {
		Device device = device();

		boolean changed = device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of("150.0"), ACTOR);

		assertThat(changed).isTrue();
		assertThat(device.getSellingDetails().getDate()).isEqualTo(LocalDate.of(2026, 5, 5));
		assertThat(device.getSellingDetails().getPrice()).isEqualTo(Money.of("150.0"));
		assertThat(device.pullDomainEvents()).extracting(DomainEvent::getClass).containsExactly(
			DeviceSellingDateChanged.class, DeviceSellingPriceChanged.class, DeviceSellingDetailsChanged.class);
	}

	@Test
	void changeSellingDetailsOnlyRecordsWhatChanged() {
		Device device = device();
		device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of("150.0"), ACTOR);
		device.pullDomainEvents();

		boolean changed = device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of("160.0"), ACTOR);

		assertThat(changed).isTrue();
		assertThat(device.pullDomainEvents()).extracting(DomainEvent::getClass)
			.containsExactly(DeviceSellingPriceChanged.class, DeviceSellingDetailsChanged.class);

		device.changeSellingDetails(LocalDate.of(2026, 6, 1), Money.of("160.0"), ACTOR);

		assertThat(device.pullDomainEvents()).extracting(DomainEvent::getClass)
			.containsExactly(DeviceSellingDateChanged.class, DeviceSellingDetailsChanged.class);
	}

	@Test
	void updateDefectsRejectsMissingReportedDefect() {
		assertThatThrownBy(() -> device().updateDefects(null, null, ACTOR)).isInstanceOf(NullPointerException.class);
	}

	@Test
	void changeSellingDetailsWithSameValuesRecordsNothing() {
		Device device = device();
		device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of("150.0"), ACTOR);
		device.pullDomainEvents();

		boolean changed = device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of("150.0"), ACTOR);

		assertThat(changed).isFalse();
		assertThat(device.pullDomainEvents()).isEmpty();
	}

	@Test
	void registerRejectsNegativePurchasePrice() {
		assertThatThrownBy(() -> Device.register(registration().purchasePrice(Money.of("-1.0")).build()))
			.isInstanceOf(DomainValidationException.class);
	}

	@Test
	void changeSellingDetailsRejectsNegativePrice() {
		Device device = device();

		assertThatThrownBy(() -> device.changeSellingDetails(LocalDate.of(2026, 5, 5), Money.of("-5.0"), ACTOR))
			.isInstanceOf(DomainValidationException.class);
		assertThat(device.pullDomainEvents()).isEmpty();
	}

	@Test
	void changeGradeOnlyWhenDifferent() {
		Device device = device();

		assertThat(device.changeGrade(grade(2), ACTOR)).isTrue();

		assertThat(device.getGrade().getId()).isEqualTo(2);
		assertThat(device.hasGrade(2)).isTrue();
		assertThat(device.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceGradeChanged.class, event -> {
				assertThat(event.getNewGradeId()).isEqualTo(2);
				assertThat(event.getDeviceId()).isEqualTo(7);
				assertThat(event.getActor()).isSameAs(ACTOR);
			});
		assertThat(device.changeGrade(grade(2), ACTOR)).isFalse();
		assertThat(device.pullDomainEvents()).isEmpty();
	}

	@Test
	void changeBatteryStatusOnlyWhenDifferent() {
		Device device = device();

		assertThat(device.changeBatteryStatus(batteryStatus(4, NOT_REPLACED), ACTOR)).isTrue();

		assertThat(device.getBatteryStatus().getId()).isEqualTo(4);
		assertThat(device.hasBatteryStatus(4)).isTrue();
		assertThat(device.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceBatteryStatusChanged.class,
				event -> assertThat(event.getNewBatteryStatusId()).isEqualTo(4));
		assertThat(device.changeBatteryStatus(batteryStatus(4, NOT_REPLACED), ACTOR)).isFalse();
		assertThat(device.changeBatteryStatus(batteryStatus(5, REPLACED_DEFECTIVE), ACTOR)).isTrue();
	}

	@Test
	void changeSellingAccessoriesOnlyWhenDifferent() {
		Device device = device();
		SellingAccessories accessories = new SellingAccessories(true, false, null);

		assertThat(device.changeSellingAccessories(accessories, ACTOR)).isTrue();

		assertThat(device.getSellingAccessories()).isEqualTo(accessories);
		assertThat(device.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceAccessoriesChanged.class, event -> {
				assertThat(event.getCharger()).isTrue();
				assertThat(event.getChargingCable()).isFalse();
				assertThat(event.getOriginalPackaging()).isNull();
			});
		assertThat(device.changeSellingAccessories(new SellingAccessories(true, false, null), ACTOR)).isFalse();
		assertThat(device.pullDomainEvents()).isEmpty();
	}

	@Test
	void assignBuyerStoresBuyerAndRecordsEvent() {
		Device device = device();

		device.assignBuyer(new BusinessPartnerId(15), ACTOR);

		assertThat(device.getBuyerBusinessPartnerId()).isEqualTo(new BusinessPartnerId(15));
		assertThat(device.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceBuyerAssigned.class, event -> {
				assertThat(event.getBuyerBusinessPartnerId()).isEqualTo(15);
				assertThat(event.getDeviceId()).isEqualTo(7);
			});
	}

	@Test
	void removeBuyerClearsBuyerAndRecordsTheFormerOne() {
		Device device = device();
		device.assignBuyer(new BusinessPartnerId(15), ACTOR);
		device.pullDomainEvents();

		device.removeBuyer(ACTOR);

		assertThat(device.getBuyerBusinessPartnerId()).isNull();
		assertThat(device.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceBuyerRemoved.class,
				event -> assertThat(event.getOldBuyerBusinessPartnerId()).isEqualTo(15));
	}

	@Test
	void exposesStateAsValueObjects() {
		Device device = Device.reconstitute()
			.id(7)
			.modelId(new ModelId(3))
			.status(status(SOLD))
			.hardwareConfig(new HardwareConfig(11, 12, 13, 14))
			.sellingDetails(new SellingDetails(LocalDate.of(2026, 3, 4), Money.of("99.90")))
			.sellingAccessories(new SellingAccessories(true, false, true))
			.batteryHealth(new BatteryHealth(88, 321))
			.invoiceNumber(5)
			.build();

		assertThat(device.getName()).isEqualTo("#7");
		assertThat(device.getDeviceId()).isEqualTo(new DeviceId(7));
		assertThat(device.getModelId()).isEqualTo(new ModelId(3));
		assertThat(device.hasStatus(SOLD.ordinal() + 1)).isTrue();
		assertThat(device.getHardwareConfig()).isEqualTo(new HardwareConfig(11, 12, 13, 14));
		assertThat(device.getSellingDetails()).isEqualTo(new SellingDetails(LocalDate.of(2026, 3, 4), Money.of("99.90")));
		assertThat(device.getSellingAccessories()).isEqualTo(new SellingAccessories(true, false, true));
		assertThat(device.getBatteryHealth()).isEqualTo(new BatteryHealth(88, 321));
		assertThat(device.hasInvoiceNumber()).isTrue();
	}

	@Test
	void reconstitutedDeviceWithoutOptionalPartsUsesEmptyDefaults() {
		Device device = Device.reconstitute().id(7).build();

		assertThat(device.getStatus()).isNull();
		assertThat(device.getGrade()).isNull();
		assertThat(device.getBatteryStatus()).isNull();
		assertThat(device.getHardwareConfig()).isEqualTo(HardwareConfig.none());
		assertThat(device.getSellingDetails()).isEqualTo(SellingDetails.none());
		assertThat(device.getSellingAccessories()).isEqualTo(SellingAccessories.none());
		assertThat(device.getBatteryHealth()).isEqualTo(new BatteryHealth(null, null));
		assertThat(device.getDefectConfirmation()).isEqualTo(DefectConfirmation.UNKNOWN);
		assertThat(device.hasInvoiceNumber()).isFalse();
		assertThat(device.hasStatus(1)).isFalse();
	}

	@Test
	void batteryHealthIsDifferentOnlyWhenValuesDiffer() {
		Device device = Device.reconstitute().id(7).batteryHealth(new BatteryHealth(90, 100)).build();

		assertThat(device.isBatteryHealthDifferent(new BatteryHealth(90, 100))).isFalse();
		assertThat(device.isBatteryHealthDifferent(new BatteryHealth(90, 101))).isTrue();
	}

	@Test
	void batteryStatusIsOutdatedWhenDerivedCodeDiffers() {
		Device withoutStatus = device();
		Device notReplaced = Device.reconstitute().id(7).batteryStatus(batteryStatus(4, NOT_REPLACED)).build();

		assertThat(withoutStatus.isBatteryStatusOutdated(new BatteryHealth(null, null))).isFalse();
		assertThat(withoutStatus.isBatteryStatusOutdated(new BatteryHealth(90, 100))).isTrue();
		assertThat(notReplaced.isBatteryStatusOutdated(new BatteryHealth(90, 100))).isFalse();
		assertThat(notReplaced.isBatteryStatusOutdated(new BatteryHealth(70, 100))).isTrue();
	}

	@Test
	void statusesWithADedicatedEventRecordThatEvent() {
		assertThat(eventClassAfterChangingTo(CREATED)).isEqualTo(DeviceCreated.class);
		assertThat(eventClassAfterChangingTo(ARRIVED)).isEqualTo(DeviceArrived.class);
		assertThat(eventClassAfterChangingTo(IN_REPAIR)).isEqualTo(DeviceInRepair.class);
		assertThat(eventClassAfterChangingTo(REPAIRED)).isEqualTo(DeviceRepaired.class);
		assertThat(eventClassAfterChangingTo(OFFERED_FOR_SALE)).isEqualTo(DeviceOfferedForSale.class);
		assertThat(eventClassAfterChangingTo(SOLD)).isEqualTo(DeviceSold.class);
	}

	@Test
	void otherStatusesRecordTheGenericStatusChangedEvent() {
		for (DeviceStatusCode code : List.of(AVAILABLE_FOR_DISASSEMBLY, ARCHIVED, RETURNED,
			NEVER_RECEIVED_MONEY_NOT_REFUNDED, NEVER_RECEIVED_MONEY_REFUNDED)) {
			assertThat(eventClassAfterChangingTo(code)).isEqualTo(DeviceStatusChanged.class);
		}
	}
}