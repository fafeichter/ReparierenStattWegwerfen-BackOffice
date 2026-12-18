package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 09.06.2026
 */
@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ModelResponse {

	@EqualsAndHashCode.Include
	@NotNull
	Integer id;

	@NotBlank
	@Size(max = 256)
	String name;

	@NotBlank
	@Size(max = 5)
	String modelNumber;

	@NotNull
	@Positive
	Short releaseYear;

	@NotNull
	@Positive
	Short releaseMonth;
}