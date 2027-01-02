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

	@Mapping(target = "priceNet", source = "priceNetto")
	DeviceInstalledSparePart toDomain(DeviceInstalledSparePartEntity entity);

	@Mapping(target = "priceNetto", source = "priceNet")
	DeviceInstalledSparePartEntity toEntity(DeviceInstalledSparePart domain);

	default Money toMoney(BigDecimal amount) {
		return Money.ofNullable(amount).orElse(null);
	}

	default BigDecimal toBigDecimal(Money money) {
		return money == null ? null : money.getAmount();
	}

	default DeviceId toDeviceId(Integer deviceId) {
		return DeviceId.ofNullable(deviceId);
	}

	default Integer deviceIdToInteger(DeviceId deviceId) {
		return DeviceId.valueOrNull(deviceId);
	}
}