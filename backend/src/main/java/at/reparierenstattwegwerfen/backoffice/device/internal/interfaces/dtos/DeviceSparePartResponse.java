package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Data
@Builder
public class DeviceSparePartResponse {

	@NotNull
	private final Integer deviceSparePartId;

	@NotNull
	private final String name;

	@NotNull
	private final BigDecimal priceNetto;

	@NotNull
	private final LocalDateTime date;
}