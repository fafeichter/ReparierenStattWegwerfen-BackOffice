package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceSummary {
	Integer deviceId;
	NamedIdRef status;
	NamedIdRef model;
	NamedIdRef appleSilicon;
	NamedIdRef unifiedMemory;
	NamedIdRef storage;
	BigDecimal earning;
	LocalDateTime lastActivity;
}