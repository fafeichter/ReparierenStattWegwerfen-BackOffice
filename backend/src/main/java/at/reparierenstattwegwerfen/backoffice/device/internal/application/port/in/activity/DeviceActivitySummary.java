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
public class DeviceActivitySummary {
	Integer deviceActivityId;
	Integer deviceId;
	String action;
	String value;
	String actor;
	LocalDateTime date;
}