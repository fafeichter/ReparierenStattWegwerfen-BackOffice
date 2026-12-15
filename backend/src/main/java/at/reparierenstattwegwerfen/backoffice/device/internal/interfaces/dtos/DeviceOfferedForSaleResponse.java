package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Data
@Builder
public class DeviceOfferedForSaleResponse {

	private final Integer deviceId;
	private final LocalDate statusDate;
	private final NamedIdResponse model;
	private final NamedIdResponse appleSilicon;
	private final NamedIdResponse unifiedMemory;
	private final NamedIdResponse storage;
}