package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Data
@Builder
public class FailedAsyncEventResponse {
	private UUID id;
	private String eventClassType;
	private LocalDateTime publicationDate;
}