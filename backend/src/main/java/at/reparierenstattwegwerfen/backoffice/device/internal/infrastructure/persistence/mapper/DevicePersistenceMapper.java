package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassification;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.*;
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
			.modelId(entity.getModelId())
			.buyingDate(entity.getBuyingDate())
			.hardwareConfig(new HardwareConfig(entity.getModelAppleSiliconId(),
				entity.getModelAppleSiliconUnifiedMemoryId(), entity.getModelStorageId(), entity.getModelColorId()))
			.url(entity.getUrl())
			.serialNumber(entity.getSerialNumber())
			.status(toDomain(entity.getStatus()))
			.statusDate(entity.getStatusDate())
			.sellerBusinessPartnerId(entity.getSellerBusinessPartnerId())
			.buyerBusinessPartnerId(entity.getBuyerBusinessPartnerId())
			.purchasePrice(toMoney(entity.getPurchasePrice()))
			.grade(toDomain(entity.getGrade()))
			.reportedDefect(entity.getReportedDefect())
			.defectConfirmation(DefectConfirmation.fromBoolean(entity.getReportedDefectConfirmed()))
			.correctedDefect(entity.getCorrectedDefect())
			.sellingDetails(new SellingDetails(entity.getSellingDate(), toMoney(entity.getSellingPrice())))
			.sellingAccessories(new SellingAccessories(entity.getSellingAccessoryCharger(),
				entity.getSellingAccessoryChargingCable(), entity.getSellingAccessoryOriginalPackaging()))
			.batteryHealth(new BatteryHealth(entity.getBatteryMaximumCapacity(), entity.getBatteryCycleCount()))
			.batteryStatus(toDomain(entity.getBatteryStatus()))
			.invoiceNumber(entity.getInvoiceNumber())
			.build();
		device.restoreVersion(entity.getVersion());
		return device;
	}

	@Mapping(target = "reportedDefectConfirmed", source = "defectConfirmation")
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
		return Money.of(amount);
	}

	default BigDecimal toBigDecimal(Money money) {
		return money == null ? null : money.getAmount();
	}

	default Boolean toBoolean(DefectConfirmation confirmation) {
		return confirmation == null ? null : confirmation.toBoolean();
	}
}