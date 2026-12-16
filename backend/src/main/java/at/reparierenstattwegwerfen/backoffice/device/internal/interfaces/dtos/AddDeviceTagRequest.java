package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Value
public class AddDeviceTagRequest {

	@NotNull
	Integer tagId;

	@JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
	public AddDeviceTagRequest(Integer tagId) {
		this.tagId = tagId;
	}
}