package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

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
public class SetDeviceSellingDetailsCommand {
	BigDecimal sellingPrice;
	LocalDate sellingDate;
}