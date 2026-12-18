package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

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
public class DeviceOrderedResponse {

	private final Integer deviceId;
	private final LocalDateTime statusDate;
	private final LocalDate buyingDate;
	private final NamedIdResponse model;
	private final NamedIdResponse appleSilicon;
	private final NamedIdResponse unifiedMemory;
	private final NamedIdResponse storage;
}