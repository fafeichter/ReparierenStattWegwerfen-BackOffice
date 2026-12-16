package at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceSparePartSummary {
	Integer deviceSparePartId;
	String name;
	BigDecimal priceNetto;
	LocalDateTime date;
}