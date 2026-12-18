package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Data
@Builder
public class DeviceToFinishResponse {

	private final Integer deviceId;
	private final DeviceStatusResponse status;
	private final LocalDateTime statusDate;
	private final NamedIdResponse model;
	private final NamedIdResponse appleSilicon;
	private final NamedIdResponse unifiedMemory;
	private final NamedIdResponse storage;

	@Data
	@Builder
	public static class DeviceStatusResponse {

		private Integer id;
		private String name;
		private Boolean isEndstatus;
		private Integer sortOrder;
		private DeviceStatusClassificationResponse deviceStatusClassification;
	}

	@Data
	@Builder
	public static class DeviceStatusClassificationResponse {

		private Integer id;
		private String name;
	}
}