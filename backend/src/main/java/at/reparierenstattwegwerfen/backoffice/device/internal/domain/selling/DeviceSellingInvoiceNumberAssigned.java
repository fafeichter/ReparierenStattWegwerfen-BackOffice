package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 28.10.2026
 */
@Getter
public class DeviceSellingInvoiceNumberAssigned extends AbstractDeviceActivityEvent {

	private final Integer invoiceNumber;

	@Builder
	public DeviceSellingInvoiceNumberAssigned(Actor actor, Integer deviceId, Integer invoiceNumber) {
		super(deviceId, actor);
		this.invoiceNumber = invoiceNumber;
	}
}