package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.NotEmpty;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Value
public class DeviceNoteRequest {

	@NotEmpty
	String text;

	@JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
	public DeviceNoteRequest(String text) {
		this.text = text;
	}
}