package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceToFinishSummary {
	Integer deviceId;
	Status status;
	LocalDateTime statusDate;
	NamedIdRef model;
	NamedIdRef appleSilicon;
	NamedIdRef unifiedMemory;
	NamedIdRef storage;

	@Value
	@Builder
	public static class Status {
		Integer id;
		String name;
		Boolean endstatus;
		Integer sortOrder;
		StatusClassification classification;
	}

	@Value
	@Builder
	public static class StatusClassification {
		Integer id;
		String name;
	}
}