package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.UpdateDeviceBatteryStatusRequest;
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
public class DeviceBatteryStatusController {

	private final DeviceBatteryStatusUseCase deviceBatteryStatusUseCase;
	private final NamedIdRestMapper namedIdMapper;

	@GetMapping("/battery-statuses")
	public List<NamedIdResponse> getAllBatteryStatus() {
		return namedIdMapper.toResponses(deviceBatteryStatusUseCase.getAllStatus());
	}

	@PutMapping("/{deviceId}/battery/status")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateBatteryStatus(@PathVariable Integer deviceId,
									@Valid @RequestBody UpdateDeviceBatteryStatusRequest request,
									Actor actor) {
		deviceBatteryStatusUseCase.updateBatteryStatus(deviceId, request.getBatteryStatusId(), actor);
	}
}