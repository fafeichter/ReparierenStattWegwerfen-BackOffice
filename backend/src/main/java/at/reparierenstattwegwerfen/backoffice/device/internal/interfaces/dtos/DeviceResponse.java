package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 28.09.2026
 */
@Data
@Builder
public class DeviceResponse {

	private Integer deviceId;
	private NamedIdResponse status;
	private NamedIdResponse model;
	private NamedIdResponse appleSilicon;
	private NamedIdResponse unifiedMemory;
	private NamedIdResponse storage;
	private Double earning;
	private LocalDateTime lastActivity;
}