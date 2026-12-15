package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.Price;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceAppleSiliconChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceColorChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceSerialNumberChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceStorageChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceUnifiedMemoryChanged;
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
import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelColorApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelStorageApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import at.reparierenstattwegwerfen.backoffice.sparepart.SparePartApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceActivityDescriber {

	private static final String NOT_AVAILABLE = "-";
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

	private final DeviceStatusRepository deviceStatusRepository;
	private final DeviceBatteryStatusRepository deviceBatteryStatusRepository;
	private final DeviceGradeRepository deviceGradeRepository;
	private final DeviceTagRepository deviceTagRepository;
	private final DeviceNoteRepository deviceNoteRepository;
	private final DeviceInstalledSparePartRepository deviceInstalledSparePartRepository;
	private final ModelAppleSiliconApi modelAppleSiliconApi;
	private final ModelUnifiedMemoryApi modelUnifiedMemoryApi;
	private final ModelColorApi modelColorApi;
	private final ModelStorageApi modelStorageApi;
	private final SparePartApi sparePartApi;
	private final BusinessPartnerLookupApi businessPartnerLookupApi;

	public String describeCreation(Integer deviceId) {
		return "#" + deviceId;
	}

	public String describe(DeviceStatusChanged event) {
		return deviceStatusRepository.getById(event.getNewStatusId()).getName();
	}

	public String describe(DeviceBatteryStatusChanged event) {
		Integer newBatteryStatusId = event.getNewBatteryStatusId();
		if (newBatteryStatusId != null) {
			return deviceBatteryStatusRepository.getById(newBatteryStatusId).getName();
		}
		return NOT_AVAILABLE;
	}

	public String describe(DeviceGradeChanged event) {
		Integer newGradeId = event.getNewGradeId();
		if (newGradeId != null) {
			return deviceGradeRepository.getById(newGradeId).getName();
		}
		return NOT_AVAILABLE;
	}

	public String describe(DeviceTagAdded event) {
		return deviceTagRepository.getById(event.getNewDeviceTagId()).getName();
	}

	public String describe(DeviceTagRemoved event) {
		return deviceTagRepository.getById(event.getOldDeviceTagId()).getName();
	}

	public String describe(DeviceAppleSiliconChanged event) {
		return modelAppleSiliconApi.getAppleSilicon(event.getModelAppleSiliconId()).getName();
	}

	public String describe(DeviceUnifiedMemoryChanged event) {
		return modelUnifiedMemoryApi.getUnifiedMemory(event.getModelUnifiedMemoryId()).getName();
	}

	public String describe(DeviceStorageChanged event) {
		return modelStorageApi.getStorage(event.getModelStorageId()).getName();
	}

	public String describe(DeviceColorChanged event) {
		return modelColorApi.getColor(event.getModelColorId()).getName();
	}

	public String describe(DeviceSerialNumberChanged event) {
		return event.getSerialNumber();
	}

	public String describe(DeviceBatteryHealthChanged event) {
		Object batteryMaximumCapacity = event.getMaximumCapacity() != null ? event.getMaximumCapacity() : NOT_AVAILABLE;
		Object batteryCycleCount = event.getCycleCount() != null ? event.getCycleCount() : NOT_AVAILABLE;

		return batteryMaximumCapacity + " % / " + batteryCycleCount + " cycles";
	}

	public String describe(DeviceReportedDefectChanged event) {
		return event.getReportedDefect();
	}

	public String describe(DeviceCorrectedDefectChanged event) {
		return event.getCorrectedDefect();
	}

	public String describe(DeviceReportedDefectConfirmed event) {
		return event.getReportedDefect();
	}

	public String describe(DeviceReportedDefectNotConfirmed event) {
		return event.getReportedDefect();
	}

	public String describe(DeviceBuyingDateChanged event) {
		return event.getBuyingDate().format(DATE_FORMAT);
	}

	public String describe(DeviceSellingDateChanged event) {
		return event.getSellingDate().format(DATE_FORMAT);
	}

	public String describe(DeviceSellingPriceChanged event) {
		return new Price(event.getSellingPrice()).formatAsEuro();
	}

	public String describe(DeviceNoteAdded event) {
		return deviceNoteRepository.getById(event.getNewNoteId()).getName();
	}

	public String describe(DeviceNoteEdited event) {
		return event.getNoteNewText();
	}

	public String describe(DeviceNoteDeleted event) {
		return event.getOldNoteText();
	}

	public String describe(DeviceSparePartAdded event) {
		DeviceInstalledSparePart installedSparePart = deviceInstalledSparePartRepository.getById(event.getDeviceSparePartId());
		Price sparePartPriceNetto = new Price(Money.toDouble(installedSparePart.getPriceNet()));

		return sparePartApi.getSparePartById(installedSparePart.getSparePartId()).getName() + ": " +
			sparePartPriceNetto.formatAsEuro();
	}

	public String describe(DeviceSparePartDeleted event) {
		Price oldSparePartPriceNetto = new Price(event.getOldDeviceSparePartPriceNetto());

		return event.getOldDeviceSparePartName() + " / " + oldSparePartPriceNetto.formatAsEuro();
	}

	public String describe(DeviceSellerAssigned event) {
		return businessPartnerLookupApi.getBusinessPartner(event.getSellerBusinessPartnerId()).getName();
	}

	public String describe(DeviceBuyerAssigned event) {
		return businessPartnerLookupApi.getBusinessPartner(event.getBuyerBusinessPartnerId()).getName();
	}

	public String describe(DeviceBuyerRemoved event) {
		return businessPartnerLookupApi.getBusinessPartner(event.getOldBuyerBusinessPartnerId()).getName();
	}

	public String describe(DeviceAccessoriesChanged event) {
		return event.getNameFormatted();
	}

	public String describe(DeviceSellingInvoiceNumberAssigned event) {
		return String.valueOf(event.getInvoiceNumber());
	}
}