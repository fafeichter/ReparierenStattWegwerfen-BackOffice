package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.DeviceBatteryHealthUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.BatteryHealthRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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

	@PostMapping("/")
	public void updateBattery(@PathVariable Integer deviceId,
							  @Valid @RequestBody BatteryHealthRequest batteryHealthRequest,
							  @AuthenticationPrincipal UserDetails currentUser) {
		deviceBatteryHealthUseCase.updateBatteryHealth(deviceId, commandMapper.toCommand(batteryHealthRequest),
			Actors.from(currentUser));
	}
}