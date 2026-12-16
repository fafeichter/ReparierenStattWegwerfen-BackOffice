package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.notes.DeviceNoteUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceNoteRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceNoteResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

	@GetMapping
	public List<DeviceNoteResponse> getDeviceNotes(@PathVariable Integer deviceId) {
		return mapper.toNoteResponses(deviceNoteUseCase.getNotesForDevice(deviceId));
	}

	@PostMapping
	public void addDeviceNote(@PathVariable Integer deviceId, @Valid @RequestBody DeviceNoteRequest request,
							  Actor actor) {
		deviceNoteUseCase.addNote(deviceId, request.getText(), actor);
	}

	@PutMapping("/{deviceNoteId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void editDeviceNote(@PathVariable Integer deviceId,
							   @PathVariable Integer deviceNoteId,
							   @Valid @RequestBody DeviceNoteRequest request,
							   Actor actor) {
		deviceNoteUseCase.editNote(deviceId, deviceNoteId, request.getText(), actor);
	}

	@DeleteMapping("/{deviceNoteId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteDeviceNote(@PathVariable Integer deviceId,
								 @PathVariable Integer deviceNoteId,
								 Actor actor) {
		deviceNoteUseCase.deleteNote(deviceId, deviceNoteId, actor);
	}
}