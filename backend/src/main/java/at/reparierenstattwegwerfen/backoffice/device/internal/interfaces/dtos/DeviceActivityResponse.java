package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Data
@Builder
public class DeviceActivityResponse {

	@NotEmpty
	private final String action;

	@NotEmpty
	private final String value;

	@NotEmpty
	private final String actor;

	@NotNull
	private Integer deviceActivityId;

	@NotNull
	private LocalDateTime date;
}