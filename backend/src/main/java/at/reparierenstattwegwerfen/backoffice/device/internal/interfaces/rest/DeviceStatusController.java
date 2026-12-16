package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.status.DeviceStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.UpdateDeviceStatusRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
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
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceStatusController {

	private final DeviceStatusUseCase deviceStatusUseCase;
	private final NamedIdRestMapper namedIdMapper;

	@GetMapping("/statuses")
	public List<NamedIdResponse> getAllNonSystemStatus() {
		return namedIdMapper.toResponses(deviceStatusUseCase.getAllNonSystemStatus());
	}

	@PutMapping("/{deviceId}/status")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateStatus(@PathVariable Integer deviceId, @Valid @RequestBody UpdateDeviceStatusRequest request,
							 Actor actor) {
		deviceStatusUseCase.updateStatusOfDevice(deviceId, request.getStatusId(), actor);
	}
}