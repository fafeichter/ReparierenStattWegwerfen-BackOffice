package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.tags.DeviceTagsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.AddDeviceTagRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 11.10.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/tags")
@RequiredArgsConstructor
public class DeviceTagsController {

	private final DeviceTagsUseCase deviceTagsUseCase;
	private final NamedIdRestMapper namedIdMapper;

	@GetMapping("/available")
	public List<NamedIdResponse> getRemainingTags(@PathVariable Integer deviceId) {
		return namedIdMapper.toResponses(deviceTagsUseCase.getRemainingTagsForDevice(deviceId));
	}

	@PostMapping
	public void addTag(@PathVariable Integer deviceId, @Valid @RequestBody AddDeviceTagRequest request,
					   Actor actor) {
		deviceTagsUseCase.addTagToDevice(deviceId, request.getTagId(), actor);
	}

	@DeleteMapping("/{tagId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeTag(@PathVariable Integer deviceId, @PathVariable Integer tagId,
						  Actor actor) {
		deviceTagsUseCase.removeTagFromDevice(deviceId, tagId, actor);
	}
}