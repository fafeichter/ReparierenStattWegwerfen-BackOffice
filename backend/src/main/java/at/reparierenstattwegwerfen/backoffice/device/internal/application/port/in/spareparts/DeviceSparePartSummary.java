package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts;

import lombok.Builder;
import lombok.Value;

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
	Double priceNetto;
	LocalDateTime date;
}