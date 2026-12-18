package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class DeviceInstalledSparePart extends AggregateRoot {

	private final Integer id;
	private final DeviceId deviceId;
	private final Integer sparePartId;
	private final Money priceNet;
	private final LocalDateTime date;

	public static DeviceInstalledSparePart install(DeviceId deviceId, Integer sparePartId, Money priceNet, Actor actor) {
		Objects.requireNonNull(priceNet, "priceNet must not be null");

		if (priceNet.isNegative()) {
			throw new DomainValidationException("Spare part price must not be negative");
		}

		DeviceInstalledSparePart sparePart = new DeviceInstalledSparePart(null, deviceId, sparePartId, priceNet,
			LocalDateTime.now());
		sparePart.recordLazily(installedId -> DeviceSparePartAdded.builder()
			.actor(actor)
			.deviceId(deviceId.value())
			.deviceSparePartId(installedId)
			.build());
		return sparePart;
	}

	public void remove(String sparePartName, Actor actor) {
		record(DeviceSparePartDeleted.builder()
			.actor(actor)
			.deviceId(deviceId.value())
			.oldDeviceSparePartId(id)
			.oldDeviceSparePartName(sparePartName)
			.oldDeviceSparePartPriceNetto(Money.amountOrNull(priceNet))
			.build());
	}
}