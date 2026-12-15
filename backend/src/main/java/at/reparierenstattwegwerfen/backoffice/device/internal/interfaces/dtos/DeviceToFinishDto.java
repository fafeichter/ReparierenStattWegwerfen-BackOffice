package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Data
@Builder
public class DeviceToFinishDto {

	private final Integer deviceId;
	private final DeviceStatus status;
	private final LocalDateTime statusDate;
	private final NamedIdDto model;
	private final NamedIdDto appleSilicon;
	private final NamedIdDto unifiedMemory;
	private final NamedIdDto storage;
}