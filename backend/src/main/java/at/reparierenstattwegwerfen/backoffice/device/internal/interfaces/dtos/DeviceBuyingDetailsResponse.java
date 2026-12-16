package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Data
@Builder
public class DeviceBuyingDetailsResponse {

	@NotNull
	@URL
	private final String url;

	@NotNull
	private final BigDecimal price;

	@NotNull
	private final NamedIdResponse seller;

	@NotNull
	private final LocalDate date;
}