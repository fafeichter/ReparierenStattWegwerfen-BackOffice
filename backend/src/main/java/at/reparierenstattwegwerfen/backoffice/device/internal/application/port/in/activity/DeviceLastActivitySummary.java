package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceLastActivitySummary {
	Integer deviceId;
	String action;
	String actor;
	LocalDateTime date;
}