package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 08.11.2026
 */
@Getter
public class DeviceAccessoriesChanged extends AbstractDeviceActivityEvent {

	private final Boolean charger;
	private final Boolean chargingCable;
	private final Boolean originalPackaging;

	@Builder
	public DeviceAccessoriesChanged(Actor actor, Integer deviceId, Boolean charger,
									Boolean chargingCable, Boolean originalPackaging) {
		super(deviceId, actor);
		this.charger = charger;
		this.chargingCable = chargingCable;
		this.originalPackaging = originalPackaging;
	}

	public String getNameFormatted() {
		String chargerVal = getValue(charger);
		String chargingCableVal = getValue(chargingCable);
		String originalPackagingVal = getValue(originalPackaging);

		return String.format("Ladegerät: %s, Ladekabel: %s, OVP: %s", chargerVal, chargingCableVal, originalPackagingVal);
	}

	private String getValue(Boolean value) {
		return (value != null && value) ? "Ja" : "Nein";
	}
}