package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Value
@Builder
public class NamedIdResponse {
	@NotNull
	Integer id;
	
	@NotNull
	String name;
}