package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Getter
public final class DeviceInstalledSparePart extends AggregateRoot {

	private final Integer id;
	private final Integer deviceId;
	private final Integer sparePartId;
	private final Money priceNet;
	private final LocalDateTime date;

	@Builder(builderMethodName = "reconstitute")
	private DeviceInstalledSparePart(Integer id, Integer deviceId, Integer sparePartId, Money priceNet,
									 LocalDateTime date) {
		this.id = id;
		this.deviceId = deviceId;
		this.sparePartId = sparePartId;
		this.priceNet = priceNet;
		this.date = date;
	}

	public static DeviceInstalledSparePart install(Integer deviceId, Integer sparePartId, Money priceNet, Actor actor) {
		Objects.requireNonNull(priceNet, "priceNet must not be null");

		if (priceNet.isNegative()) {
			throw new DomainValidationException("Spare part price must not be negative");
		}

		DeviceInstalledSparePart sparePart = new DeviceInstalledSparePart(null, deviceId, sparePartId, priceNet,
			LocalDateTime.now());
		sparePart.recordLazily(installedId -> DeviceSparePartAdded.builder()
			.actor(actor)
			.deviceId(deviceId)
			.deviceSparePartId(installedId)
			.build());
		return sparePart;
	}

	public void remove(String sparePartName, Actor actor) {
		record(DeviceSparePartDeleted.builder()
			.actor(actor)
			.deviceId(deviceId)
			.oldDeviceSparePartId(id)
			.oldDeviceSparePartName(sparePartName)
			.oldDeviceSparePartPriceNetto(Money.amountOrNull(priceNet))
			.build());
	}
}