package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.tags.DeviceTagsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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

	@PostMapping("/")
	public void addTag(@PathVariable Integer deviceId, @RequestBody Integer newTagId,
					   @AuthenticationPrincipal UserDetails currentUser) {
		deviceTagsUseCase.addTagToDevice(deviceId, newTagId, Actors.from(currentUser));
	}

	@DeleteMapping("/")
	public void removeTag(@PathVariable Integer deviceId, @RequestBody Integer tagId,
						  @AuthenticationPrincipal UserDetails currentUser) {
		deviceTagsUseCase.removeTagFromDevice(deviceId, tagId, Actors.from(currentUser));
	}
}