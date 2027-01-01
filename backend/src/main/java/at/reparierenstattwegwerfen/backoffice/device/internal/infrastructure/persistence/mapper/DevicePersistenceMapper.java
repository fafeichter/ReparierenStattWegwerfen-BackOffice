package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceDefects;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassification;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AdUrl;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Mapper
public interface DevicePersistenceMapper {

	default Device toDomain(DeviceEntity entity) {
		if (entity == null) {
			return null;
		}

		Device device = Device.reconstitute()
			.id(entity.getId())
			.modelId(ModelId.ofNullable(entity.getModelId()))
			.buyingDate(entity.getBuyingDate())
			.hardwareConfig(toHardwareConfig(entity))
			.url(AdUrl.ofNullable(entity.getUrl()))
			.serialNumber(SerialNumber.ofNullable(entity.getSerialNumber()))
			.status(toDomain(entity.getStatus()))
			.statusDate(entity.getStatusDate())
			.sellerBusinessPartnerId(BusinessPartnerId.ofNullable(entity.getSellerBusinessPartnerId()))
			.buyerBusinessPartnerId(BusinessPartnerId.ofNullable(entity.getBuyerBusinessPartnerId()))
			.purchasePrice(toMoney(entity.getPurchasePrice()))
			.grade(toDomain(entity.getGrade()))
			.defects(toDefects(entity))
			.sellingDetails(new SellingDetails(entity.getSellingDate(), toMoney(entity.getSellingPrice())))
			.sellingAccessories(toSellingAccessories(entity))
			.batteryHealth(toBatteryHealth(entity))
			.batteryStatus(toDomain(entity.getBatteryStatus()))
			.invoiceNumber(entity.getInvoiceNumber())
			.build();
		device.restoreVersion(entity.getVersion());

		return device;
	}

	default HardwareConfig toHardwareConfig(DeviceEntity entity) {
		return new HardwareConfig(entity.getModelAppleSiliconId(), entity.getModelAppleSiliconUnifiedMemoryId(),
			entity.getModelStorageId(), entity.getModelColorId());
	}

	default BatteryHealth toBatteryHealth(DeviceEntity entity) {
		return new BatteryHealth(entity.getBatteryMaximumCapacity(), entity.getBatteryCycleCount());
	}

	default DeviceDefects toDefects(DeviceEntity entity) {
		return new DeviceDefects(entity.getReportedDefect(),
			DefectConfirmation.fromBoolean(entity.getReportedDefectConfirmed()), entity.getCorrectedDefect());
	}

	default SellingAccessories toSellingAccessories(DeviceEntity entity) {
		return new SellingAccessories(entity.getSellingAccessoryCharger(), entity.getSellingAccessoryChargingCable(),
			entity.getSellingAccessoryOriginalPackaging());
	}

	@Mapping(target = "reportedDefect", source = "defects.reportedDefect")
	@Mapping(target = "reportedDefectConfirmed", source = "defects.confirmation")
	@Mapping(target = "correctedDefect", source = "defects.correctedDefect")
	@Mapping(target = "modelAppleSiliconId", source = "hardwareConfig.appleSiliconId")
	@Mapping(target = "modelAppleSiliconUnifiedMemoryId", source = "hardwareConfig.appleSiliconUnifiedMemoryId")
	@Mapping(target = "modelStorageId", source = "hardwareConfig.storageId")
	@Mapping(target = "modelColorId", source = "hardwareConfig.colorId")
	@Mapping(target = "sellingDate", source = "sellingDetails.date")
	@Mapping(target = "sellingPrice", source = "sellingDetails.price")
	@Mapping(target = "sellingAccessoryCharger", source = "sellingAccessories.charger")
	@Mapping(target = "sellingAccessoryChargingCable", source = "sellingAccessories.chargingCable")
	@Mapping(target = "sellingAccessoryOriginalPackaging", source = "sellingAccessories.originalPackaging")
	@Mapping(target = "batteryMaximumCapacity", source = "batteryHealth.maximumCapacity")
	@Mapping(target = "batteryCycleCount", source = "batteryHealth.cycleCount")
	DeviceEntity toEntity(Device domain);

	default DeviceStatus toDomain(DeviceStatusEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceStatus.reconstitute()
			.id(entity.getId())
			.code(entity.getCode())
			.name(entity.getName())
			.isEndstatus(entity.getIsEndstatus())
			.sortOrder(entity.getSortOrder())
			.deviceStatusClassification(toDomain(entity.getDeviceStatusClassification()))
			.build();
	}

	DeviceStatusEntity toEntity(DeviceStatus domain);

	default DeviceStatusClassification toDomain(DeviceStatusClassificationEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceStatusClassification.reconstitute()
			.id(entity.getId())
			.code(entity.getCode())
			.name(entity.getName())
			.build();
	}

	DeviceStatusClassificationEntity toEntity(DeviceStatusClassification domain);

	default DeviceGrade toDomain(DeviceGradeEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceGrade.reconstitute()
			.id(entity.getId())
			.tier(entity.getTier())
			.description(entity.getDescription())
			.sortOrder(entity.getSortOrder())
			.build();
	}

	DeviceGradeEntity toEntity(DeviceGrade domain);

	default DeviceBatteryStatus toDomain(DeviceBatteryStatusEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceBatteryStatus.reconstitute()
			.id(entity.getId())
			.code(entity.getCode())
			.name(entity.getName())
			.sortOrder(entity.getSortOrder())
			.build();
	}

	DeviceBatteryStatusEntity toEntity(DeviceBatteryStatus domain);

	default Money toMoney(BigDecimal amount) {
		return Money.ofNullable(amount).orElse(null);
	}

	default BigDecimal toBigDecimal(Money money) {
		return Money.amountOrNull(money);
	}

	default Integer modelIdToInteger(ModelId modelId) {
		return ModelId.valueOrNull(modelId);
	}

	default Integer businessPartnerIdToInteger(BusinessPartnerId businessPartnerId) {
		return BusinessPartnerId.valueOrNull(businessPartnerId);
	}

	default String adUrlToString(AdUrl url) {
		return AdUrl.valueOrNull(url);
	}

	default String serialNumberToString(SerialNumber serialNumber) {
		return SerialNumber.valueOrNull(serialNumber);
	}

	default Boolean toBoolean(DefectConfirmation confirmation) {
		return confirmation == null ? null : confirmation.toBoolean();
	}
}