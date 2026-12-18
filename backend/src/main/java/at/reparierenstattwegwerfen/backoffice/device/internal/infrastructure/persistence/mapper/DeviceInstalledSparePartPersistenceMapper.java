package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceInstalledSparePartEntity;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Mapper
public interface DeviceInstalledSparePartPersistenceMapper {

	default DeviceInstalledSparePart toDomain(DeviceInstalledSparePartEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceInstalledSparePart.reconstitute()
			.id(entity.getId())
			.deviceId(DeviceId.ofNullable(entity.getDeviceId()))
			.sparePartId(entity.getSparePartId())
			.priceNet(Money.ofNullable(entity.getPriceNetto()).orElse(null))
			.date(entity.getDate())
			.build();
	}

	@Mapping(target = "priceNetto", source = "priceNet")
	DeviceInstalledSparePartEntity toEntity(DeviceInstalledSparePart domain);

	default BigDecimal toBigDecimal(Money money) {
		return money == null ? null : money.getAmount();
	}

	default Integer deviceIdToInteger(DeviceId deviceId) {
		return DeviceId.valueOrNull(deviceId);
	}
}