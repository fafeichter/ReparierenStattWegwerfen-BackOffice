package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteEdited;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRemoved;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceActivityRecordingServiceEventMappingTests {

	private static final Actor ACTOR = Actor.of("tester");
	private static final int DEVICE_ID = 5;

	private final DeviceActivityRepository activityRepository = mock(DeviceActivityRepository.class);
	private final DeviceActivityTypeRepository activityTypeRepository = mock(DeviceActivityTypeRepository.class);
	private final DeviceActivityDescriber describer = mock(DeviceActivityDescriber.class, invocation -> "described");
	private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceActivityRecordingService service = new DeviceActivityRecordingService(activityRepository,
		activityTypeRepository, describer, eventPublisher);

	static Stream<Arguments> eventsWithTheirActivityType() {
		return Stream.of(
			handled(DeviceActivityTypeCode.DEVICE_CREATED,
				service -> service.on(new DeviceCreated(ACTOR, DEVICE_ID, null, 1))),
			handled(DeviceActivityTypeCode.STATUS_CHANGED,
				service -> service.on(DeviceStatusChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).oldStatusId(1).newStatusId(2).build())),
			handled(DeviceActivityTypeCode.BATTERY_STATUS_CHANGED,
				service -> service.on(DeviceBatteryStatusChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).newBatteryStatusId(1).build())),
			handled(DeviceActivityTypeCode.GRADE_CHANGED,
				service -> service.on(DeviceGradeChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).newGradeId(1).build())),
			handled(DeviceActivityTypeCode.TAG_ADDED,
				service -> service.on(DeviceTagAdded.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).newDeviceTagId(1).build())),
			handled(DeviceActivityTypeCode.TAG_REMOVED,
				service -> service.on(DeviceTagRemoved.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).oldDeviceTagId(1).build())),
			handled(DeviceActivityTypeCode.APPLE_SILICON_CHANGED,
				service -> service.on(DeviceAppleSiliconChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).modelAppleSiliconId(1).build())),
			handled(DeviceActivityTypeCode.UNIFIED_MEMORY_CHANGED,
				service -> service.on(DeviceUnifiedMemoryChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).modelUnifiedMemoryId(1).build())),
			handled(DeviceActivityTypeCode.STORAGE_CHANGED,
				service -> service.on(DeviceStorageChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).modelStorageId(1).build())),
			handled(DeviceActivityTypeCode.COLOR_CHANGED,
				service -> service.on(DeviceColorChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).modelColorId(1).build())),
			handled(DeviceActivityTypeCode.SERIAL_NUMBER_CHANGED,
				service -> service.on(DeviceSerialNumberChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).serialNumber("ABC").build())),
			handled(DeviceActivityTypeCode.BATTERY_HEALTH_CHANGED,
				service -> service.on(DeviceBatteryHealthChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).maximumCapacity(90).cycleCount(10).build())),
			handled(DeviceActivityTypeCode.REPORTED_DEFECT_CHANGED,
				service -> service.on(DeviceReportedDefectChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).reportedDefect("defect").build())),
			handled(DeviceActivityTypeCode.CORRECTED_DEFECT_CHANGED,
				service -> service.on(DeviceCorrectedDefectChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).correctedDefect("fixed").build())),
			handled(DeviceActivityTypeCode.REPORTED_DEFECT_CONFIRMED,
				service -> service.on(DeviceReportedDefectConfirmed.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).reportedDefect("defect").build())),
			handled(DeviceActivityTypeCode.REPORTED_DEFECT_NOT_CONFIRMED,
				service -> service.on(DeviceReportedDefectNotConfirmed.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).reportedDefect("defect").correctedDefect("none").build())),
			handled(DeviceActivityTypeCode.BUYING_DATE_CHANGED,
				service -> service.on(DeviceBuyingDateChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).buyingDate(LocalDate.of(2026, 1, 2)).build())),
			handled(DeviceActivityTypeCode.SELLING_DATE_CHANGED,
				service -> service.on(DeviceSellingDateChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).sellingDate(LocalDate.of(2026, 1, 2)).build())),
			handled(DeviceActivityTypeCode.SELLING_PRICE_CHANGED,
				service -> service.on(DeviceSellingPriceChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).sellingPrice(BigDecimal.TEN).build())),
			handled(DeviceActivityTypeCode.NOTE_ADDED,
				service -> service.on(DeviceNoteAdded.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).newNoteId(1).build())),
			handled(DeviceActivityTypeCode.NOTE_EDITED,
				service -> service.on(DeviceNoteEdited.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).noteId(1).noteNewText("text").build())),
			handled(DeviceActivityTypeCode.NOTE_DELETED,
				service -> service.on(DeviceNoteDeleted.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).oldNoteId(1).oldNoteText("text").build())),
			handled(DeviceActivityTypeCode.SPARE_PART_ADDED,
				service -> service.on(DeviceSparePartAdded.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).deviceSparePartId(1).build())),
			handled(DeviceActivityTypeCode.SPARE_PART_DELETED,
				service -> service.on(DeviceSparePartDeleted.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).oldDeviceSparePartId(1).oldDeviceSparePartName("part")
					.oldDeviceSparePartPriceNetto(BigDecimal.TEN).build())),
			handled(DeviceActivityTypeCode.SELLER_ASSIGNED,
				service -> service.on(DeviceSellerAssigned.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).sellerBusinessPartnerId(1).build())),
			handled(DeviceActivityTypeCode.BUYER_ASSIGNED,
				service -> service.on(DeviceBuyerAssigned.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).buyerBusinessPartnerId(1).build())),
			handled(DeviceActivityTypeCode.BUYER_REMOVED,
				service -> service.on(DeviceBuyerRemoved.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).oldBuyerBusinessPartnerId(1).build())),
			handled(DeviceActivityTypeCode.ACCESSORIES_CHANGED,
				service -> service.on(DeviceAccessoriesChanged.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).charger(true).chargingCable(false).originalPackaging(true).build())),
			handled(DeviceActivityTypeCode.INVOICE_NUMBER_ASSIGNED,
				service -> service.on(DeviceSellingInvoiceNumberAssigned.builder()
					.actor(ACTOR).deviceId(DEVICE_ID).invoiceNumber(7).build()))
		);
	}

	private static Arguments handled(DeviceActivityTypeCode code, Consumer<DeviceActivityRecordingService> handler) {
		return Arguments.of(code, handler);
	}

	@ParameterizedTest
	@MethodSource("eventsWithTheirActivityType")
	void recordsEveryEventWithTheMatchingActivityType(DeviceActivityTypeCode code,
													  Consumer<DeviceActivityRecordingService> handler) {
		DeviceActivityType type = DeviceActivityType.reconstitute().id(1).code(code).name(code.name()).build();
		when(activityTypeRepository.getByCode(code)).thenReturn(type);
		when(activityRepository.save(any(DeviceActivity.class))).thenReturn(42);

		handler.accept(service);

		ArgumentCaptor<DeviceActivity> activity = ArgumentCaptor.forClass(DeviceActivity.class);
		verify(activityRepository).save(activity.capture());
		assertThat(activity.getValue().getActivityType()).isSameAs(type);
		assertThat(activity.getValue().getName()).isEqualTo("described");
		assertThat(activity.getValue().getActor()).isEqualTo("tester");
		assertThat(activity.getValue().getDeviceId()).isEqualTo(new DeviceId(DEVICE_ID));
		ArgumentCaptor<DeviceActivityCreated> published = ArgumentCaptor.forClass(DeviceActivityCreated.class);
		verify(eventPublisher).publishEvent(published.capture());
		assertThat(published.getValue().getDeviceActivityId()).isEqualTo(42);
	}

	@Test
	void takesTheTimestampOfTheEventForCrossDomainEvents() {
		DeviceBuyerAssigned event = DeviceBuyerAssigned.builder()
			.actor(ACTOR).deviceId(DEVICE_ID).buyerBusinessPartnerId(3).build();
		DeviceActivityType type = DeviceActivityType.reconstitute()
			.id(1).code(DeviceActivityTypeCode.BUYER_ASSIGNED).name("Buyer").build();
		when(activityTypeRepository.getByCode(DeviceActivityTypeCode.BUYER_ASSIGNED)).thenReturn(type);

		service.on(event);

		ArgumentCaptor<DeviceActivity> activity = ArgumentCaptor.forClass(DeviceActivity.class);
		verify(activityRepository).save(activity.capture());
		assertThat(activity.getValue().getDate()).isEqualTo(event.getOccurredAt());
	}
}