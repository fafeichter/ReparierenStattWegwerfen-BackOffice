package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Data
@Builder
public class DeviceOrderedDto {

	private final Integer deviceId;
	private final LocalDateTime statusDate;
	private final LocalDate buyingDate;
	private final NamedIdDto model;
	private final NamedIdDto appleSilicon;
	private final NamedIdDto unifiedMemory;
	private final NamedIdDto storage;
}