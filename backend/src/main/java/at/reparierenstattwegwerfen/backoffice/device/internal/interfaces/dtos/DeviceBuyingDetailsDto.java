package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Data
@Builder
public class DeviceBuyingDetailsDto {

	@NotNull
	@URL
	private final String url;

	@NotNull
	private final Double price;

	@NotNull
	private final NamedIdDto seller;

	@NotNull
	private final LocalDate date;
}