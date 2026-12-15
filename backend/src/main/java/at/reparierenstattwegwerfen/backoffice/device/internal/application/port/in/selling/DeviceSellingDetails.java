package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceSellingDetails {
	Double price;
	NamedIdRef buyer;
	LocalDate date;
}