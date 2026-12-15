package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.notes;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceNoteSummary {
	Integer noteId;
	String text;
	LocalDateTime date;
}