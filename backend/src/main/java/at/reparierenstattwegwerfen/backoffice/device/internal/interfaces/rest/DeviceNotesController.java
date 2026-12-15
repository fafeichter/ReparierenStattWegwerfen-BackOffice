package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.notes.DeviceNoteUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceNoteResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/notes")
@RequiredArgsConstructor
public class DeviceNotesController {

	private final DeviceNoteUseCase deviceNoteUseCase;
	private final DeviceItemsRestMapper mapper;

	@GetMapping("/")
	public List<DeviceNoteResponse> getDeviceNotes(@PathVariable Integer deviceId) {
		return mapper.toNoteResponses(deviceNoteUseCase.getNotesForDevice(deviceId));
	}

	@PostMapping("/")
	public void addDeviceNote(@PathVariable Integer deviceId, @RequestBody String text,
							  @AuthenticationPrincipal UserDetails currentUser) {
		deviceNoteUseCase.addNote(deviceId, text, Actors.from(currentUser));
	}

	@PutMapping("/{deviceNoteId}")
	public void editDeviceNote(@PathVariable Integer deviceId,
							   @PathVariable Integer deviceNoteId,
							   @RequestBody @Valid @NotEmpty String noteNewText,
							   @AuthenticationPrincipal UserDetails currentUser) {
		deviceNoteUseCase.editNote(deviceId, deviceNoteId, noteNewText, Actors.from(currentUser));
	}

	@DeleteMapping("/{deviceNoteId}")
	public void deleteDeviceNote(@PathVariable Integer deviceId,
								 @PathVariable Integer deviceNoteId,
								 @AuthenticationPrincipal UserDetails currentUser) {
		deviceNoteUseCase.deleteNote(deviceId, deviceNoteId, Actors.from(currentUser));
	}
}