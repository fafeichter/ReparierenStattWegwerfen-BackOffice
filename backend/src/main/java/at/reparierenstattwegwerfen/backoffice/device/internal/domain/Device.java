package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
@Setter
public class Device implements NamedId {
	private Integer id;
	private Integer modelId;
	private LocalDate buyingDate;
	private Integer modelAppleSiliconId;
	private Integer modelAppleSiliconUnifiedMemoryId;
	private Integer modelStorageId;
	private Integer modelColorId;
	private String url;
	private String serialNumber;
	private DeviceStatus status;
	private LocalDateTime statusDate;
	private Integer sellerBusinessPartnerId;
	private Integer buyerBusinessPartnerId;
	private Double purchasePrice;
	private DeviceGrade grade;
	private String reportedDefect;
	private Boolean reportedDefectConfirmed;
	private String correctedDefect;
	private LocalDate sellingDate;
	private Boolean sellingAccessoryCharger;
	private Boolean sellingAccessoryChargingCable;
	private Boolean sellingAccessoryOriginalPackaging;
	private Integer batteryMaximumCapacity;
	private Integer batteryCycleCount;
	private DeviceBatteryStatus batteryStatus;
	private Double sellingPrice;
	private Integer invoiceNumber;

	@Override
	public String getName() {
		return "#" + getId();
	}

	public Integer getStatusId() {
		return status != null ? status.getId() : null;
	}

	public Integer getGradeId() {
		return grade != null ? grade.getId() : null;
	}

	public Integer getBatteryStatusId() {
		return batteryStatus != null ? batteryStatus.getId() : null;
	}

	public boolean changeSerialNumber(String newSerialNumber) {
		if (Objects.equals(newSerialNumber, serialNumber)) {
			return false;
		}
		serialNumber = newSerialNumber;
		return true;
	}

	public boolean changeReportedDefect(String newReportedDefect) {
		if (Objects.equals(newReportedDefect, reportedDefect)) {
			return false;
		}
		reportedDefect = newReportedDefect;
		return true;
	}

	public boolean changeCorrectedDefect(String newCorrectedDefect) {
		if (Objects.equals(newCorrectedDefect, correctedDefect)) {
			return false;
		}
		correctedDefect = newCorrectedDefect;
		reportedDefectConfirmed = false;
		return true;
	}

	public void confirmReportedDefect() {
		reportedDefectConfirmed = true;
		correctedDefect = null;
	}

	public boolean isReportedDefectConfirmedOrUnknown() {
		return reportedDefectConfirmed == null || reportedDefectConfirmed;
	}

	public boolean changeBatteryHealth(BatteryHealth health) {
		if (Objects.equals(health.getCycleCount(), batteryCycleCount)
			&& Objects.equals(health.getMaximumCapacity(), batteryMaximumCapacity)) {
			return false;
		}
		batteryMaximumCapacity = health.getMaximumCapacity();
		batteryCycleCount = health.getCycleCount();
		return true;
	}

	public boolean isBatteryStatusOutdated(BatteryHealth health) {
		return !Objects.equals(health.determineStatusId(), getBatteryStatusId());
	}

	public void changeSellingDetails(LocalDate newSellingDate, Double newSellingPrice) {
		sellingDate = newSellingDate;
		sellingPrice = newSellingPrice;
	}

	public boolean hasInvoiceNumber() {
		return invoiceNumber != null;
	}

	public boolean changeSellingAccessories(Boolean charger, Boolean chargingCable, Boolean originalPackaging) {
		if (Objects.equals(sellingAccessoryCharger, charger)
			&& Objects.equals(sellingAccessoryChargingCable, chargingCable)
			&& Objects.equals(sellingAccessoryOriginalPackaging, originalPackaging)) {
			return false;
		}
		sellingAccessoryCharger = charger;
		sellingAccessoryChargingCable = chargingCable;
		sellingAccessoryOriginalPackaging = originalPackaging;
		return true;
	}

	public void changeStatus(DeviceStatus newStatus, LocalDateTime changedAt) {
		status = newStatus;
		statusDate = changedAt;
	}

	public HardwareChange changeHardware(Integer appleSiliconId, Integer unifiedMemoryId, Integer storageId, Integer colorId) {
		boolean appleSiliconChanged = !Objects.equals(appleSiliconId, modelAppleSiliconId);
		boolean unifiedMemoryChanged = !Objects.equals(unifiedMemoryId, modelAppleSiliconUnifiedMemoryId);
		boolean storageChanged = !Objects.equals(storageId, modelStorageId);
		boolean colorChanged = !Objects.equals(colorId, modelColorId);
		if (appleSiliconChanged) {
			modelAppleSiliconId = appleSiliconId;
		}
		if (unifiedMemoryChanged) {
			modelAppleSiliconUnifiedMemoryId = unifiedMemoryId;
		}
		if (storageChanged) {
			modelStorageId = storageId;
		}
		if (colorChanged) {
			modelColorId = colorId;
		}
		return new HardwareChange(appleSiliconChanged, unifiedMemoryChanged, storageChanged, colorChanged);
	}
}