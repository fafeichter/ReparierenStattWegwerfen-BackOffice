package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.DeviceBatteryStatusUseCase;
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
public class DeviceBatteryStatusController {

	private final DeviceBatteryStatusUseCase deviceBatteryStatusUseCase;
	private final NamedIdRestMapper namedIdMapper;

	@GetMapping("/battery/status")
	public List<NamedIdResponse> getAllBatteryStatus() {
		return namedIdMapper.toResponses(deviceBatteryStatusUseCase.getAllStatus());
	}

	@PostMapping("/{deviceId}/battery/status")
	public void updateBatteryStatus(@PathVariable Integer deviceId, @RequestBody Integer newBatteryStatusId,
									@AuthenticationPrincipal UserDetails currentUser) {
		deviceBatteryStatusUseCase.updateBatteryStatus(deviceId, newBatteryStatusId, Actors.from(currentUser));
	}
}