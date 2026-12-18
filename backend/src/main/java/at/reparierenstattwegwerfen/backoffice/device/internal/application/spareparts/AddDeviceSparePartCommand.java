package at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class AddDeviceSparePartCommand {
	Integer sparePartId;
	BigDecimal priceNetto;
}