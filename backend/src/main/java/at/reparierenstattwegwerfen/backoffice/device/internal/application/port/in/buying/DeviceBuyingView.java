package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceBuyingView {
	String url;
	Double price;
	NamedIdRef seller;
	LocalDate date;
}