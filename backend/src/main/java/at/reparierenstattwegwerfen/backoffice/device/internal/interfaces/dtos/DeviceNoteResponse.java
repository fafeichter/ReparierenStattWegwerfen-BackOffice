package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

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
public class DeviceNoteResponse {

	@NotNull
	private final Integer noteId;

	@NotNull
	private final String text;

	@NotNull
	private final LocalDateTime date;
}