package at.reparierenstattwegwerfen.backoffice.device.internal.application.buying;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceBuyingDetails {
	String url;
	BigDecimal price;
	NamedIdRef seller;
	LocalDate date;
}