package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 28.09.2026
 */
@Data
@Builder
public class DeviceDto {

	private Integer deviceId;
	private NamedIdDto status;
	private NamedIdDto model;
	private NamedIdDto appleSilicon;
	private NamedIdDto unifiedMemory;
	private NamedIdDto storage;
	private Double earning;
	private LocalDateTime lastActivity;
}