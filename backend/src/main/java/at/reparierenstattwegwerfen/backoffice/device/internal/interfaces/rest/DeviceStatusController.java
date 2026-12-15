package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.status.DeviceStatusUseCase;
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
 * @since 29.06.2026
 */
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceStatusController {

	private final DeviceStatusUseCase deviceStatusUseCase;
	private final NamedIdRestMapper namedIdMapper;

	@GetMapping("/status")
	public List<NamedIdResponse> getAllNonSystemStatus() {
		return namedIdMapper.toResponses(deviceStatusUseCase.getAllNonSystemStatus());
	}

	@PostMapping("/{deviceId}/status")
	public void updateStatus(@PathVariable Integer deviceId, @RequestBody Integer newStatusId,
							 @AuthenticationPrincipal UserDetails currentUser) {
		deviceStatusUseCase.updateStatusOfDevice(deviceId, newStatusId, Actors.from(currentUser));
	}
}