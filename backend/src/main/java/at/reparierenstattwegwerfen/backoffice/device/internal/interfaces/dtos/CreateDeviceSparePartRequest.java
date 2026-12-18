package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 25.09.2026
 */
@Data
public class CreateDeviceSparePartRequest {

	@NotNull
	private final Integer sparePartId;

	@NotNull
	@Positive
	private final BigDecimal priceNetto;
}