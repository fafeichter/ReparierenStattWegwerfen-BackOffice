package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public final class Device extends AggregateRoot implements NamedId {

	@Getter
	private Integer id;

	@Getter
	private ModelId modelId;

	@Getter
	private LocalDate buyingDate;

	@Getter
	private HardwareConfig hardwareConfig;

	@Getter
	private AdUrl url;

	@Getter
	private SerialNumber serialNumber;

	@Getter
	private DeviceStatus status;

	@Getter
	private LocalDateTime statusDate;

	@Getter
	private BusinessPartnerId sellerBusinessPartnerId;

	@Getter
	private BusinessPartnerId buyerBusinessPartnerId;

	@Getter
	private Money purchasePrice;

	@Getter
	private DeviceGrade grade;

	@Getter
	private String reportedDefect;

	@Getter
	private DefectConfirmation defectConfirmation;

	@Getter
	private String correctedDefect;

	@Getter
	private SellingDetails sellingDetails;

	@Getter
	private SellingAccessories sellingAccessories;

	@Getter
	private BatteryHealth batteryHealth;

	@Getter
	private DeviceBatteryStatus batteryStatus;

	@Getter
	private Integer invoiceNumber;

	@Builder(builderMethodName = "reconstitute")
	private Device(Integer id, ModelId modelId, LocalDate buyingDate, HardwareConfig hardwareConfig, AdUrl url,
				   SerialNumber serialNumber, DeviceStatus status, LocalDateTime statusDate,
				   BusinessPartnerId sellerBusinessPartnerId, BusinessPartnerId buyerBusinessPartnerId,
				   Money purchasePrice,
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

    public static Device create(DeviceCreation creation) {
        validate(creation);
        Actor actor = creation.getActor();
		Actor system = Actor.system();
        HardwareConfig hardware = creation.getHardwareConfig();
        BatteryHealth health = creation.getBatteryHealth();
		LocalDateTime now = LocalDateTime.now();

		Device device = Device.reconstitute()
                .modelId(creation.getModelId())
                .buyingDate(creation.getBuyingDate())
                .url(creation.getUrl())
                .status(creation.getCreatedStatus())
			.statusDate(now)
			.hardwareConfig(hardware)
			.batteryHealth(health)
                .batteryStatus(health.determineStatusCode() != null ? creation.getBatteryStatus() : null)
                .serialNumber(creation.getSerialNumber())
                .purchasePrice(creation.getPurchasePrice())
                .reportedDefect(creation.getReportedDefect())
                .sellerBusinessPartnerId(creation.getSellerBusinessPartnerId())
			.build();

        device.recordLazily(id -> new DeviceCreated(actor, id, null, creation.getCreatedStatus().getId()));
		device.recordLazily(id -> DeviceBuyingDateChanged.builder()
			.actor(actor)
			.deviceId(id)
                .buyingDate(creation.getBuyingDate())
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
                    .newBatteryStatusId(creation.getBatteryStatus() != null ? creation.getBatteryStatus().getId() : null)
				.build());
		}

        if (creation.getSerialNumber() != null) {
			device.recordLazily(id -> DeviceSerialNumberChanged.builder()
				.actor(system)
				.deviceId(id)
                    .serialNumber(creation.getSerialNumber().value())
				.build());
		}

		device.recordLazily(id -> DeviceReportedDefectChanged.builder()
			.actor(system)
			.deviceId(id)
                .reportedDefect(creation.getReportedDefect())
			.build());
		device.recordLazily(id -> DeviceSellerAssigned.builder()
			.actor(system)
                .sellerBusinessPartnerId(creation.getSellerBusinessPartnerId().value())
			.deviceId(id)
			.build());

		return device;
	}

    private static void validate(DeviceCreation creation) {
        Objects.requireNonNull(creation.getModelId(), "modelId must not be null");
        Objects.requireNonNull(creation.getCreatedStatus(), "createdStatus must not be null");
        Objects.requireNonNull(creation.getHardwareConfig(), "hardwareConfig must not be null");
        Objects.requireNonNull(creation.getBatteryHealth(), "batteryHealth must not be null");
        Objects.requireNonNull(creation.getReportedDefect(), "reportedDefect must not be null");
        Objects.requireNonNull(creation.getSellerBusinessPartnerId(), "sellerBusinessPartnerId must not be null");
        Objects.requireNonNull(creation.getUrl(), "url must not be null");
        Objects.requireNonNull(creation.getPurchasePrice(), "purchasePrice must not be null");
        if (creation.getPurchasePrice().isNegative()) {
			throw new DomainValidationException("Purchase price must not be negative");
		}
	}

	@Override
	public String getName() {
		return "#" + getId();
	}

	public DeviceId getDeviceId() {
		return DeviceId.ofNullable(id);
	}

	public boolean hasInvoiceNumber() {
		return invoiceNumber != null;
	}

	public boolean hasStatus(Integer statusId) {
		return Objects.equals(statusId(), statusId);
	}

	public boolean hasGrade(Integer gradeId) {
		return Objects.equals(grade != null ? grade.getId() : null, gradeId);
	}

	public boolean hasBatteryStatus(Integer batteryStatusId) {
		return Objects.equals(batteryStatus != null ? batteryStatus.getId() : null, batteryStatusId);
	}

	public boolean isBatteryHealthDifferent(BatteryHealth health) {
		return !batteryHealth.equals(health);
	}

	public boolean isBatteryStatusOutdated(BatteryHealth health) {
		return batteryStatus == null ? health.determineStatusCode() != null : batteryStatus.getCode() != health.determineStatusCode();
	}

	public boolean changeSerialNumber(SerialNumber newSerialNumber, Actor actor) {
		if (Objects.equals(newSerialNumber, serialNumber)) {
			return false;
		}

		serialNumber = newSerialNumber;
		record(DeviceSerialNumberChanged.builder()
			.actor(actor)
			.deviceId(id)
			.serialNumber(SerialNumber.valueOrNull(newSerialNumber))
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
		Objects.requireNonNull(newReportedDefect, "reportedDefect must not be null");
		String normalizedCorrectedDefect = newCorrectedDefect == null || newCorrectedDefect.isBlank()
			? null : newCorrectedDefect;

		boolean reportedDefectChanged = !newReportedDefect.equals(reportedDefect);
		boolean correctedDefectChanged = !Objects.equals(normalizedCorrectedDefect, correctedDefect);

		if (!reportedDefectChanged && !correctedDefectChanged) {
			return false;
		}

		if (reportedDefectChanged) {
			reportedDefect = newReportedDefect;
			record(DeviceReportedDefectChanged.builder()
				.actor(actor)
				.deviceId(id)
				.reportedDefect(newReportedDefect)
				.build());
		}

		if (correctedDefectChanged) {
			if (normalizedCorrectedDefect == null) {
				confirmReportedDefect(actor);
			} else {
				correctDefect(normalizedCorrectedDefect, actor);
			}
		}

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

	private void correctDefect(String newCorrectedDefect, Actor actor) {
		boolean wasConfirmedOrUnknown = defectConfirmation.isConfirmedOrUnknown();
		defectConfirmation = DefectConfirmation.NOT_CONFIRMED;
		correctedDefect = newCorrectedDefect;

		if (wasConfirmedOrUnknown) {
			record(DeviceReportedDefectNotConfirmed.builder()
				.actor(actor)
				.deviceId(id)
				.reportedDefect(reportedDefect)
				.correctedDefect(newCorrectedDefect)
				.build());
		}
		record(DeviceCorrectedDefectChanged.builder()
			.actor(actor)
			.deviceId(id)
			.correctedDefect(newCorrectedDefect)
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

	public void assignBuyer(BusinessPartnerId buyerId, Actor actor) {
		buyerBusinessPartnerId = Objects.requireNonNull(buyerId, "buyerId must not be null");
		record(DeviceBuyerAssigned.builder()
			.actor(actor)
			.buyerBusinessPartnerId(buyerId.value())
			.deviceId(id)
			.build());
	}

	public void removeBuyer(Actor actor) {
		BusinessPartnerId oldBuyerId = buyerBusinessPartnerId;
		buyerBusinessPartnerId = null;
		record(DeviceBuyerRemoved.builder()
			.actor(actor)
			.oldBuyerBusinessPartnerId(BusinessPartnerId.valueOrNull(oldBuyerId))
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

	public boolean changeSellingDetails(LocalDate newSellingDate, Money newSellingPrice, Actor actor) {
		if (newSellingPrice != null && newSellingPrice.isNegative()) {
			throw new DomainValidationException("Selling price must not be negative");
		}

		boolean dateChanged = !Objects.equals(sellingDetails.getDate(), newSellingDate);
		boolean priceChanged = !Objects.equals(sellingDetails.getPrice(), newSellingPrice);

		if (!dateChanged && !priceChanged) {
			return false;
		}

		sellingDetails = new SellingDetails(newSellingDate, newSellingPrice);
		if (dateChanged) {
			record(DeviceSellingDateChanged.builder()
				.actor(actor)
				.deviceId(id)
				.sellingDate(newSellingDate)
				.build());
		}
		if (priceChanged) {
			record(DeviceSellingPriceChanged.builder()
				.actor(actor)
				.deviceId(id)
				.sellingPrice(Money.amountOrNull(newSellingPrice))
				.build());
		}
		record(DeviceSellingDetailsChanged.builder()
			.actor(actor)
			.deviceId(id)
			.build());

		return true;
	}

	private Integer statusId() {
		return status != null ? status.getId() : null;
	}

	private void transitionTo(DeviceStatus newStatus, Actor actor) {
		Integer oldStatusId = statusId();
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