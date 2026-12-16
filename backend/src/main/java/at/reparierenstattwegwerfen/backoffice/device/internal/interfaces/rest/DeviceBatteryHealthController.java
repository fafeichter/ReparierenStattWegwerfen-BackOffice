package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryHealthUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.BatteryHealthRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/battery/health")
@RequiredArgsConstructor
public class DeviceBatteryHealthController {

	private final DeviceBatteryHealthUseCase deviceBatteryHealthUseCase;
	private final DeviceCommandRestMapper commandMapper;

	@PutMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateBattery(@PathVariable Integer deviceId,
							  @Valid @RequestBody BatteryHealthRequest batteryHealthRequest,
							  Actor actor) {
		deviceBatteryHealthUseCase.updateBatteryHealth(deviceId, commandMapper.toCommand(batteryHealthRequest),
			actor);
	}
}