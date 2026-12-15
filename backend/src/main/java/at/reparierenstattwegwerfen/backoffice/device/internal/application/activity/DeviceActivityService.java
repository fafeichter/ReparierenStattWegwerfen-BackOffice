package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerDetailsService;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsSeller;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerUnsetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivityItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceLastActivityItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteEdited;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRemoved;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.config.DeviceActivityListener;
import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.ModelColorDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.ModelStorageDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryDetailsService;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.sparepart.SparePartService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.List;

import static java.time.format.DateTimeFormatter.ofPattern;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceActivityService implements DeviceActivityUseCase {

	private final DeviceActivityRepository deviceActivityRepository;
	private final DeviceActivityTypeRepository deviceActivityTypeRepository;
	private final DeviceStatusRepository deviceStatusRepository;
	private final DeviceBatteryStatusRepository deviceBatteryStatusRepository;
	private final DeviceGradeRepository deviceGradeRepository;
	private final DeviceTagRepository deviceTagRepository;
	private final DeviceNoteRepository deviceNoteRepository;
	private final ModelAppleSiliconDetailsService modelAppleSiliconDetailsService;
	private final ModelUnifiedMemoryDetailsService modelUnifiedMemoryDetailsService;
	private final ModelColorDetailsService modelColorDetailsService;
	private final ModelStorageDetailsService modelStorageDetailsService;
	private final DeviceInstalledSparePartRepository deviceInstalledSparePartRepository;
	private final SparePartService sparePartService;
	private final BusinessPartnerDetailsService businessPartnerDetailsService;
	private final ApplicationEventPublisher events;

	@DeviceActivityListener
	public void on(DeviceCreated event) {
		Integer deviceId = event.getDeviceId();
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName("#" + deviceId);
		deviceActivity.setDeviceId(deviceId);
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(1));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceStatusChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(deviceStatusRepository.getDeviceStatusById(event.getNewStatusId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(2));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceBatteryStatusChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		Integer newBatteryStatusId = event.getNewBatteryStatusId();
		String activityValue;
		if (newBatteryStatusId != null) {
			activityValue = deviceBatteryStatusRepository.getBatteryStatusById(newBatteryStatusId).getName();
		} else {
			activityValue = "-";
		}
		deviceActivity.setName(activityValue);
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(3));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceGradeChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);

		Integer newGradeId = event.getNewGradeId();
		String activityValue;
		if (newGradeId != null) {
			activityValue = deviceGradeRepository.getDeviceGradeById(newGradeId).getName();
		} else {
			activityValue = "-";
		}
		deviceActivity.setName(activityValue);
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(4));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceTagAdded event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(deviceTagRepository.getTagById(event.getNewDeviceTagId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(5));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceTagRemoved event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(deviceTagRepository.getTagById(event.getOldDeviceTagId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(6));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceAppleSiliconChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(modelAppleSiliconDetailsService.getAppleSilicon(event.getModelAppleSiliconId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(7));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceUnifiedMemoryChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(modelUnifiedMemoryDetailsService.getUnifiedMemory(event.getModelUnifiedMemoryId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(8));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceStorageChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(modelStorageDetailsService.getStorage(event.getModelStorageId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(9));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceColorChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(modelColorDetailsService.getColor(event.getModelColorId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(10));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceSerialNumberChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getSerialNumber());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(11));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceBatteryHealthChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		Object batteryMaximumCapacity = event.getMaximumCapacity() != null ? event.getMaximumCapacity() : "-";
		Object batteryCycleCount = event.getCycleCount() != null ? event.getCycleCount() : "-";

		deviceActivity.setName(batteryMaximumCapacity + " % / " + batteryCycleCount + " cycles");
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(27));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceReportedDefectChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getReportedDefect());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(12));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceCorrectedDefectChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getCorrectedDefect());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(13));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceBuyingDateChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getBuyingDate().format(ofPattern("dd.MM.yyyy")));
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(14));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceSellingDateChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getSellingDate().format(ofPattern("dd.MM.yyyy")));
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(15));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceSellingPriceChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(new Price(event.getSellingPrice()).formatAsEuro());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(25));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceNoteAdded event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(deviceNoteRepository.getDeviceNoteById(event.getNewNoteId()).getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(16));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceNoteEdited event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getNoteNewText());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(26));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceNoteDeleted event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getOldNoteText());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(17));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceSparePartAdded event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		DeviceInstalledSparePart deviceInstalledSparePart = deviceInstalledSparePartRepository.getInstalledSparePartById(event.getDeviceSparePartId());
		Price sparePartPriceNetto = new Price(deviceInstalledSparePart.getPriceNetto());
		deviceActivity.setName(sparePartService.getSparePartById(deviceInstalledSparePart.getSparePartId()).getName() + ": " +
			sparePartPriceNetto.formatAsEuro());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(18));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceSparePartDeleted event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		Price oldSparePartPriceNetto = new Price(event.getOldDeviceSparePartPriceNetto());
		deviceActivity.setName(event.getOldDeviceSparePartName() + " / " + oldSparePartPriceNetto.formatAsEuro());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(19));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceBusinessPartnerSetAsSeller event) {
		DeviceActivity deviceActivity = new DeviceActivity(event.getExactTimestamp(), event.getActor());
		NamedIdRef businessPartner = businessPartnerDetailsService.getBusinessPartner(event.getSellerBusinessPartnerId());
		deviceActivity.setName(businessPartner.getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(20));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceBusinessPartnerSetAsBuyer event) {
		DeviceActivity deviceActivity = new DeviceActivity(event.getExactTimestamp(), event.getActor());
		NamedIdRef businessPartner = businessPartnerDetailsService.getBusinessPartner(event.getBuyerBusinessPartnerId());
		deviceActivity.setName(businessPartner.getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(21));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceBusinessPartnerUnsetAsBuyer event) {
		DeviceActivity deviceActivity = new DeviceActivity(event.getExactTimestamp(), event.getActor());
		NamedIdRef businessPartner = businessPartnerDetailsService.getBusinessPartner(event.getOldBuyerBusinessPartnerId());
		deviceActivity.setName(businessPartner.getName());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(29));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceAccessoriesChanged event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getNameFormatted());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(28));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceReportedDefectConfirmed event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getReportedDefect());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(22));

		save(deviceActivity);
	}

	@DeviceActivityListener
	public void on(DeviceReportedDefectNotConfirmed event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(event.getReportedDefect());
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(23));

		save(deviceActivity);
	}

	@TransactionalEventListener
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void on(DeviceSellingInvoiceNumberAssigned event) {
		DeviceActivity deviceActivity = new DeviceActivity(event);
		deviceActivity.setName(String.valueOf(event.getInvoiceNumber()));
		deviceActivity.setDeviceId(event.getDeviceId());
		deviceActivity.setActivityType(deviceActivityTypeRepository.getDeviceActivityById(24));

		save(deviceActivity);
	}

	@Transactional(readOnly = true)
	@Override
	public List<DeviceActivityItem> getActivitiesForDevice(Integer deviceId) {
		return deviceActivityRepository.getDeviceActivitiesForDevice(deviceId)
			.stream()
			.map(this::toActivityItem)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceActivityItem getActivity(Integer deviceActivityId) {
		return toActivityItem(deviceActivityRepository.getDeviceActivityById(deviceActivityId));
	}

	@Transactional(readOnly = true)
	public LocalDateTime getLastActivityDateForDevice(Integer deviceId) {
		return deviceActivityRepository.getLastActivityDateForDevice(deviceId);
	}

	@Transactional(readOnly = true)
	@Override
	public List<DeviceLastActivityItem> getLastActivities(Pageable page) {
		return deviceActivityRepository.getLastActivities(page)
			.stream()
			.map(this::toLastActivityItem)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceLastActivityItem getLastActivity(Integer deviceActivityId) {
		return toLastActivityItem(deviceActivityRepository.getDeviceActivityById(deviceActivityId));
	}

	private DeviceActivityItem toActivityItem(DeviceActivity activity) {
		return DeviceActivityItem.builder()
			.deviceActivityId(activity.getId())
			.deviceId(activity.getDeviceId())
			.action(activity.getActivityType().getName())
			.value(activity.getName())
			.actor(activity.getActor())
			.date(activity.getDate())
			.build();
	}

	private DeviceLastActivityItem toLastActivityItem(DeviceActivity activity) {
		return DeviceLastActivityItem.builder()
			.deviceId(activity.getDeviceId())
			.action(activity.getActivityType().getName())
			.actor(activity.getActor())
			.date(activity.getDate())
			.build();
	}

	private void save(DeviceActivity deviceActivity) {
		Integer deviceActivityId = deviceActivityRepository.saveDeviceActivity(deviceActivity);

		DeviceActivityCreated deviceActivityCreatedEvent = DeviceActivityCreated.builder()
			.source(this)
			.deviceActivityId(deviceActivityId)
			.build();
		events.publishEvent(deviceActivityCreatedEvent);
	}
}