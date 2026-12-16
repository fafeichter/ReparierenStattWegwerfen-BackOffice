package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceAppleSiliconChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceColorChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceSerialNumberChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceStorageChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceUnifiedMemoryChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDetailsChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceArrived;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceInRepair;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceOfferedForSale;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceRepaired;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceSold;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class Device extends AggregateRoot implements NamedId {

	private Integer id;
	private Integer modelId;
	private LocalDate buyingDate;
	private HardwareConfig hardwareConfig;
	private String url;
	private String serialNumber;
	private DeviceStatus status;
	private LocalDateTime statusDate;
	private Integer sellerBusinessPartnerId;
	private Integer buyerBusinessPartnerId;
	private Money purchasePrice;
	private DeviceGrade grade;
	private String reportedDefect;
	private DefectConfirmation defectConfirmation;
	private String correctedDefect;
	private SellingDetails sellingDetails;
	private SellingAccessories sellingAccessories;
	private BatteryHealth batteryHealth;
	private DeviceBatteryStatus batteryStatus;
	private Integer invoiceNumber;

	@Builder(builderMethodName = "reconstitute")
	private Device(Integer id, Integer modelId, LocalDate buyingDate, HardwareConfig hardwareConfig, String url,
				   String serialNumber, DeviceStatus status, LocalDateTime statusDate,
				   Integer sellerBusinessPartnerId, Integer buyerBusinessPartnerId, Money purchasePrice,
				   DeviceGrade grade, String reportedDefect, DefectConfirmation defectConfirmation,
				   String correctedDefect, SellingDetails sellingDetails, SellingAccessories sellingAccessories,
				   BatteryHealth batteryHealth, DeviceBatteryStatus batteryStatus, Integer invoiceNumber) {
		this.id = id;
		this.modelId = modelId;
		this.buyingDate = buyingDate;
		this.hardwareConfig = hardwareConfig != null ? hardwareConfig : HardwareConfig.none();
		this.url = url;
		this.serialNumber = serialNumber;
		this.status = status;
		this.statusDate = statusDate;
		this.sellerBusinessPartnerId = sellerBusinessPartnerId;
		this.buyerBusinessPartnerId = buyerBusinessPartnerId;
		this.purchasePrice = purchasePrice;
		this.grade = grade;
		this.reportedDefect = reportedDefect;
		this.defectConfirmation = defectConfirmation != null ? defectConfirmation : DefectConfirmation.UNKNOWN;
		this.correctedDefect = correctedDefect;
		this.sellingDetails = sellingDetails != null ? sellingDetails : SellingDetails.none();
		this.sellingAccessories = sellingAccessories != null ? sellingAccessories : SellingAccessories.none();
		this.batteryHealth = batteryHealth != null ? batteryHealth : new BatteryHealth(null, null);
		this.batteryStatus = batteryStatus;
		this.invoiceNumber = invoiceNumber;
	}

	public static Device register(DeviceRegistration registration) {
		Actor actor = registration.getActor();
		Actor system = Actor.system();
		HardwareConfig hardware = registration.getHardwareConfig();
		BatteryHealth health = registration.getBatteryHealth();
		LocalDateTime now = LocalDateTime.now();

		Device device = Device.reconstitute()
			.modelId(registration.getModelId())
			.buyingDate(registration.getBuyingDate())
			.url(registration.getUrl())
			.status(registration.getCreatedStatus())
			.statusDate(now)
			.hardwareConfig(hardware)
			.batteryHealth(health)
			.batteryStatus(health.determineStatusCode() != null ? registration.getBatteryStatus() : null)
			.serialNumber(registration.getSerialNumber())
			.purchasePrice(registration.getPurchasePrice())
			.reportedDefect(registration.getReportedDefect())
			.sellerBusinessPartnerId(registration.getSellerBusinessPartnerId())
			.build();

		device.recordLazily(id -> new DeviceCreated(actor, id, null, registration.getCreatedStatus().getId()));
		device.recordLazily(id -> DeviceBuyingDateChanged.builder()
			.actor(actor)
			.deviceId(id)
			.buyingDate(registration.getBuyingDate())
			.build());

		if (hardware.getAppleSiliconId() != null) {
			device.recordLazily(id -> DeviceAppleSiliconChanged.builder()
				.actor(system)
				.deviceId(id)
				.modelAppleSiliconId(hardware.getAppleSiliconId())
				.build());
		}
		if (hardware.getAppleSiliconUnifiedMemoryId() != null) {
			device.recordLazily(id -> DeviceUnifiedMemoryChanged.builder()
				.actor(system)
				.deviceId(id)
				.modelUnifiedMemoryId(hardware.getAppleSiliconUnifiedMemoryId())
				.build());
		}
		if (hardware.getStorageId() != null) {
			device.recordLazily(id -> DeviceStorageChanged.builder()
				.actor(system)
				.deviceId(id)
				.modelStorageId(hardware.getStorageId())
				.build());
		}
		if (hardware.getColorId() != null) {
			device.recordLazily(id -> DeviceColorChanged.builder()
				.actor(system)
				.deviceId(id)
				.modelColorId(hardware.getColorId())
				.build());
		}
		if (health.getMaximumCapacity() != null || health.getCycleCount() != null) {
			device.recordLazily(id -> DeviceBatteryHealthChanged.builder()
				.actor(system)
				.deviceId(id)
				.maximumCapacity(health.getMaximumCapacity())
				.cycleCount(health.getCycleCount())
				.build());
		}
		if (health.determineStatusCode() != null) {
			device.recordLazily(id -> DeviceBatteryStatusChanged.builder()
				.actor(system)
				.deviceId(id)
				.newBatteryStatusId(registration.getBatteryStatus() != null ? registration.getBatteryStatus().getId() : null)
				.build());
		}
		if (registration.getSerialNumber() != null) {
			device.recordLazily(id -> DeviceSerialNumberChanged.builder()
				.actor(system)
				.deviceId(id)
				.serialNumber(registration.getSerialNumber())
				.build());
		}
		device.recordLazily(id -> DeviceReportedDefectChanged.builder()
			.actor(system)
			.deviceId(id)
			.reportedDefect(registration.getReportedDefect())
			.build());
		device.recordLazily(id -> DeviceSellerAssigned.builder()
			.actor(system)
			.sellerBusinessPartnerId(registration.getSellerBusinessPartnerId())
			.deviceId(id)
			.build());

		return device;
	}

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

	public Integer getModelAppleSiliconId() {
		return hardwareConfig.getAppleSiliconId();
	}

	public Integer getModelAppleSiliconUnifiedMemoryId() {
		return hardwareConfig.getAppleSiliconUnifiedMemoryId();
	}

	public Integer getModelStorageId() {
		return hardwareConfig.getStorageId();
	}

	public Integer getModelColorId() {
		return hardwareConfig.getColorId();
	}

	public LocalDate getSellingDate() {
		return sellingDetails.getDate();
	}

	public Money getSellingPrice() {
		return sellingDetails.getPrice();
	}

	public Boolean getSellingAccessoryCharger() {
		return sellingAccessories.getCharger();
	}

	public Boolean getSellingAccessoryChargingCable() {
		return sellingAccessories.getChargingCable();
	}

	public Boolean getSellingAccessoryOriginalPackaging() {
		return sellingAccessories.getOriginalPackaging();
	}

	public Integer getBatteryMaximumCapacity() {
		return batteryHealth.getMaximumCapacity();
	}

	public Integer getBatteryCycleCount() {
		return batteryHealth.getCycleCount();
	}

	public boolean hasInvoiceNumber() {
		return invoiceNumber != null;
	}

	public boolean hasStatus(Integer statusId) {
		return Objects.equals(getStatusId(), statusId);
	}

	public boolean hasGrade(Integer gradeId) {
		return Objects.equals(getGradeId(), gradeId);
	}

	public boolean hasBatteryStatus(Integer batteryStatusId) {
		return Objects.equals(getBatteryStatusId(), batteryStatusId);
	}

	public boolean isBatteryHealthDifferent(BatteryHealth health) {
		return !batteryHealth.equals(health);
	}

	public boolean isBatteryStatusOutdated(BatteryHealth health) {
		return batteryStatus == null ? health.determineStatusCode() != null : batteryStatus.getCode() != health.determineStatusCode();
	}

	public boolean changeSerialNumber(String newSerialNumber, Actor actor) {
		if (Objects.equals(newSerialNumber, serialNumber)) {
			return false;
		}
		serialNumber = newSerialNumber;
		record(DeviceSerialNumberChanged.builder()
			.actor(actor)
			.deviceId(id)
			.serialNumber(newSerialNumber)
			.build());
		return true;
	}

	public boolean changeHardware(HardwareConfig newConfig, Actor actor) {
		boolean appleSiliconChanged = !Objects.equals(newConfig.getAppleSiliconId(), hardwareConfig.getAppleSiliconId());
		boolean unifiedMemoryChanged = !Objects.equals(newConfig.getAppleSiliconUnifiedMemoryId(),
			hardwareConfig.getAppleSiliconUnifiedMemoryId());
		boolean storageChanged = !Objects.equals(newConfig.getStorageId(), hardwareConfig.getStorageId());
		boolean colorChanged = !Objects.equals(newConfig.getColorId(), hardwareConfig.getColorId());

		if (!(appleSiliconChanged || unifiedMemoryChanged || storageChanged || colorChanged)) {
			return false;
		}
		hardwareConfig = newConfig;

		if (appleSiliconChanged) {
			record(DeviceAppleSiliconChanged.builder()
				.actor(actor)
				.deviceId(id)
				.modelAppleSiliconId(newConfig.getAppleSiliconId())
				.build());
		}
		if (unifiedMemoryChanged) {
			record(DeviceUnifiedMemoryChanged.builder()
				.actor(actor)
				.deviceId(id)
				.modelUnifiedMemoryId(newConfig.getAppleSiliconUnifiedMemoryId())
				.build());
		}
		if (storageChanged) {
			record(DeviceStorageChanged.builder()
				.actor(actor)
				.deviceId(id)
				.modelStorageId(newConfig.getStorageId())
				.build());
		}
		if (colorChanged) {
			record(DeviceColorChanged.builder()
				.actor(actor)
				.deviceId(id)
				.modelColorId(newConfig.getColorId())
				.build());
		}
		return true;
	}

	public boolean changeGrade(DeviceGrade newGrade, Actor actor) {
		if (hasGrade(newGrade.getId())) {
			return false;
		}
		grade = newGrade;
		record(DeviceGradeChanged.builder()
			.actor(actor)
			.deviceId(id)
			.newGradeId(newGrade.getId())
			.build());
		return true;
	}

	public boolean changeBatteryStatus(DeviceBatteryStatus newBatteryStatus, Actor actor) {
		if (hasBatteryStatus(newBatteryStatus.getId())) {
			return false;
		}
		batteryStatus = newBatteryStatus;
		record(DeviceBatteryStatusChanged.builder()
			.actor(actor)
			.deviceId(id)
			.newBatteryStatusId(newBatteryStatus.getId())
			.build());
		return true;
	}

	public boolean updateBatteryHealth(BatteryHealth newHealth, DeviceBatteryStatus derivedStatus, Actor actor) {
		if (!isBatteryHealthDifferent(newHealth)) {
			return false;
		}
		boolean statusOutdated = isBatteryStatusOutdated(newHealth);
		batteryHealth = newHealth;
		if (statusOutdated) {
			batteryStatus = derivedStatus;
		}
		record(DeviceBatteryHealthChanged.builder()
			.actor(actor)
			.deviceId(id)
			.maximumCapacity(newHealth.getMaximumCapacity())
			.cycleCount(newHealth.getCycleCount())
			.build());
		if (statusOutdated) {
			record(DeviceBatteryStatusChanged.builder()
				.actor(Actor.system())
				.deviceId(id)
				.newBatteryStatusId(derivedStatus != null ? derivedStatus.getId() : null)
				.build());
		}
		return true;
	}

	public boolean updateDefects(String newReportedDefect, String newCorrectedDefect, Actor actor) {
		boolean reportedDefectChanged = !newReportedDefect.equals(reportedDefect);
		if (reportedDefectChanged) {
			reportedDefect = newReportedDefect;
		}

		boolean wasConfirmedOrUnknown = defectConfirmation.isConfirmedOrUnknown();
		boolean correctedDefectChanged = !Objects.equals(newCorrectedDefect, correctedDefect);
		if (correctedDefectChanged) {
			correctedDefect = newCorrectedDefect;
			defectConfirmation = DefectConfirmation.NOT_CONFIRMED;
		}

		if (!reportedDefectChanged && !correctedDefectChanged) {
			return false;
		}

		List<DomainEvent> deferred = new ArrayList<>();
		if (reportedDefectChanged) {
			DomainEvent event = DeviceReportedDefectChanged.builder()
				.actor(actor)
				.deviceId(id)
				.reportedDefect(newReportedDefect)
				.build();
			deferred.add(event);
		}

		if (correctedDefectChanged) {
			if (wasConfirmedOrUnknown) {
				DomainEvent event = DeviceReportedDefectNotConfirmed.builder()
					.actor(actor)
					.deviceId(id)
					.reportedDefect(reportedDefect)
					.correctedDefect(newCorrectedDefect)
					.build();
				deferred.add(event);
			}
			if (newCorrectedDefect != null && !newCorrectedDefect.isBlank()) {
				DomainEvent event = DeviceCorrectedDefectChanged.builder()
					.actor(actor)
					.deviceId(id)
					.correctedDefect(newCorrectedDefect)
					.build();
				deferred.add(event);
			} else {
				confirmReportedDefect(actor);
			}
		}

		recordAll(deferred);
		return true;
	}

	public void confirmReportedDefect(Actor actor) {
		defectConfirmation = DefectConfirmation.CONFIRMED;
		correctedDefect = null;
		record(DeviceReportedDefectConfirmed.builder()
			.actor(actor)
			.deviceId(id)
			.reportedDefect(reportedDefect)
			.build());
	}

	public void changeSellingDetails(LocalDate newSellingDate, Money newSellingPrice, Actor actor) {
		sellingDetails = new SellingDetails(newSellingDate, newSellingPrice);
		record(DeviceSellingDateChanged.builder()
			.actor(actor)
			.deviceId(id)
			.sellingDate(newSellingDate)
			.build());
		record(DeviceSellingPriceChanged.builder()
			.actor(actor)
			.deviceId(id)
			.sellingPrice(Money.toDouble(newSellingPrice))
			.build());
		record(DeviceSellingDetailsChanged.builder()
			.actor(actor)
			.deviceId(id)
			.build());
	}

	public boolean changeSellingAccessories(SellingAccessories newAccessories, Actor actor) {
		if (sellingAccessories.equals(newAccessories)) {
			return false;
		}
		sellingAccessories = newAccessories;
		record(DeviceAccessoriesChanged.builder()
			.actor(actor)
			.deviceId(id)
			.charger(newAccessories.getCharger())
			.chargingCable(newAccessories.getChargingCable())
			.originalPackaging(newAccessories.getOriginalPackaging())
			.build());
		return true;
	}

	public void assignBuyer(Integer buyerId, Actor actor) {
		buyerBusinessPartnerId = buyerId;
		record(DeviceBuyerAssigned.builder()
			.actor(actor)
			.buyerBusinessPartnerId(buyerId)
			.deviceId(id)
			.build());
	}

	public void removeBuyer(Actor actor) {
		Integer oldBuyerId = buyerBusinessPartnerId;
		buyerBusinessPartnerId = null;
		record(DeviceBuyerRemoved.builder()
			.actor(actor)
			.oldBuyerBusinessPartnerId(oldBuyerId)
			.deviceId(id)
			.build());
	}

	public boolean changeStatus(DeviceStatus newStatus, Actor actor) {
		if (hasStatus(newStatus.getId())) {
			return false;
		}
		transitionTo(newStatus, actor);
		return true;
	}

	public void archive(DeviceStatus archivedStatus) {
		transitionTo(archivedStatus, Actor.system());
	}

	public boolean assignInvoiceNumber(Integer newInvoiceNumber) {
		if (hasInvoiceNumber()) {
			return false;
		}
		invoiceNumber = newInvoiceNumber;
		record(DeviceSellingInvoiceNumberAssigned.builder()
			.actor(Actor.system())
			.deviceId(id)
			.invoiceNumber(newInvoiceNumber)
			.build());
		return true;
	}

	private void transitionTo(DeviceStatus newStatus, Actor actor) {
		Integer oldStatusId = getStatusId();
		DeviceStatusChanged event = statusChangedEvent(actor, oldStatusId, newStatus);
		status = newStatus;
		statusDate = event.getOccurredAt();
		record(event);
	}

	private DeviceStatusChanged statusChangedEvent(Actor actor, Integer oldStatusId, DeviceStatus newStatus) {
		Integer newStatusId = newStatus.getId();
		return switch (newStatus.getCode()) {
			case CREATED -> new DeviceCreated(actor, id, oldStatusId, newStatusId);
			case ARRIVED -> new DeviceArrived(actor, id, oldStatusId, newStatusId);
			case IN_REPAIR -> new DeviceInRepair(actor, id, oldStatusId, newStatusId);
			case REPAIRED -> new DeviceRepaired(actor, id, oldStatusId, newStatusId);
			case OFFERED_FOR_SALE -> new DeviceOfferedForSale(actor, id, oldStatusId, newStatusId);
			case SOLD -> new DeviceSold(actor, id, oldStatusId, newStatusId);
			default -> new DeviceStatusChanged(actor, id, oldStatusId, newStatusId);
		};
	}
}