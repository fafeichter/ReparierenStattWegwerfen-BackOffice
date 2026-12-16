package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityType;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceAppleSiliconChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceColorChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceSerialNumberChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceStorageChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceUnifiedMemoryChanged;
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
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceActivityRecordingService {

	private final DeviceActivityRepository deviceActivityRepository;
	private final DeviceActivityTypeRepository deviceActivityTypeRepository;
	private final DeviceActivityDescriber describer;
	private final ApplicationEventPublisher events;

	@DeviceActivityListener
	public void on(DeviceCreated event) {
		record(event, DeviceActivityTypeCode.DEVICE_CREATED, describer.describeCreation(event.getDeviceId()));
	}

	@DeviceActivityListener
	public void on(DeviceStatusChanged event) {
		record(event, DeviceActivityTypeCode.STATUS_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceBatteryStatusChanged event) {
		record(event, DeviceActivityTypeCode.BATTERY_STATUS_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceGradeChanged event) {
		record(event, DeviceActivityTypeCode.GRADE_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceTagAdded event) {
		record(event, DeviceActivityTypeCode.TAG_ADDED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceTagRemoved event) {
		record(event, DeviceActivityTypeCode.TAG_REMOVED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceAppleSiliconChanged event) {
		record(event, DeviceActivityTypeCode.APPLE_SILICON_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceUnifiedMemoryChanged event) {
		record(event, DeviceActivityTypeCode.UNIFIED_MEMORY_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceStorageChanged event) {
		record(event, DeviceActivityTypeCode.STORAGE_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceColorChanged event) {
		record(event, DeviceActivityTypeCode.COLOR_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceSerialNumberChanged event) {
		record(event, DeviceActivityTypeCode.SERIAL_NUMBER_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceBatteryHealthChanged event) {
		record(event, DeviceActivityTypeCode.BATTERY_HEALTH_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceReportedDefectChanged event) {
		record(event, DeviceActivityTypeCode.REPORTED_DEFECT_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceCorrectedDefectChanged event) {
		record(event, DeviceActivityTypeCode.CORRECTED_DEFECT_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceBuyingDateChanged event) {
		record(event, DeviceActivityTypeCode.BUYING_DATE_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceSellingDateChanged event) {
		record(event, DeviceActivityTypeCode.SELLING_DATE_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceSellingPriceChanged event) {
		record(event, DeviceActivityTypeCode.SELLING_PRICE_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceNoteAdded event) {
		record(event, DeviceActivityTypeCode.NOTE_ADDED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceNoteEdited event) {
		record(event, DeviceActivityTypeCode.NOTE_EDITED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceNoteDeleted event) {
		record(event, DeviceActivityTypeCode.NOTE_DELETED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceSparePartAdded event) {
		record(event, DeviceActivityTypeCode.SPARE_PART_ADDED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceSparePartDeleted event) {
		record(event, DeviceActivityTypeCode.SPARE_PART_DELETED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceSellerAssigned event) {
		record(event.getDeviceId(), event.getActor(), event.getOccurredAt(), DeviceActivityTypeCode.SELLER_ASSIGNED,
			describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceBuyerAssigned event) {
		record(event.getDeviceId(), event.getActor(), event.getOccurredAt(), DeviceActivityTypeCode.BUYER_ASSIGNED,
			describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceBuyerRemoved event) {
		record(event.getDeviceId(), event.getActor(), event.getOccurredAt(), DeviceActivityTypeCode.BUYER_REMOVED,
			describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceAccessoriesChanged event) {
		record(event, DeviceActivityTypeCode.ACCESSORIES_CHANGED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceReportedDefectConfirmed event) {
		record(event, DeviceActivityTypeCode.REPORTED_DEFECT_CONFIRMED, describer.describe(event));
	}

	@DeviceActivityListener
	public void on(DeviceReportedDefectNotConfirmed event) {
		record(event, DeviceActivityTypeCode.REPORTED_DEFECT_NOT_CONFIRMED, describer.describe(event));
	}

	@TransactionalEventListener
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void on(DeviceSellingInvoiceNumberAssigned event) {
		record(event, DeviceActivityTypeCode.INVOICE_NUMBER_ASSIGNED, describer.describe(event));
	}

	private void record(AbstractDeviceActivityEvent event, DeviceActivityTypeCode activityTypeCode, String description) {
		record(event.getDeviceId(), event.getActor(), event.getOccurredAt(), activityTypeCode, description);
	}

	private void record(Integer deviceId, Actor actor, LocalDateTime occurredAt, DeviceActivityTypeCode activityTypeCode, String description) {
		DeviceActivityType activityType = deviceActivityTypeRepository.getByCode(activityTypeCode);
		DeviceActivity activity = DeviceActivity.record(deviceId, actor, occurredAt, activityType, description);

		Integer deviceActivityId = deviceActivityRepository.save(activity);

		DeviceActivityCreated deviceActivityCreatedEvent = DeviceActivityCreated.builder()
			.deviceActivityId(deviceActivityId)
			.build();
		events.publishEvent(deviceActivityCreatedEvent);
	}
}