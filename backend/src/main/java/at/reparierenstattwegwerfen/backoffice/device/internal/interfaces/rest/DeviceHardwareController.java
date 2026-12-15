package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.hardware.DeviceHardwareUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.UpdateHardwareConfigRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/hardware")
@RequiredArgsConstructor
public class DeviceHardwareController {

	private final DeviceHardwareUseCase deviceHardwareUseCase;
	private final DeviceCommandRestMapper commandMapper;

	@PostMapping("/")
	public void updateHardwareConfig(@PathVariable Integer deviceId,
									 @Valid @RequestBody UpdateHardwareConfigRequest updateHardwareConfigRequest,
									 @AuthenticationPrincipal UserDetails currentUser) {
		deviceHardwareUseCase.updateHardwareConfigOfDevice(deviceId, commandMapper.toCommand(updateHardwareConfigRequest),
			Actors.from(currentUser));
	}

	@PostMapping("/serial-number")
	public void updateSerialNumber(@PathVariable Integer deviceId, @RequestBody(required = false) String newSerialNumber,
								   @AuthenticationPrincipal UserDetails currentUser) {
		deviceHardwareUseCase.updateSerialNumber(deviceId, newSerialNumber, Actors.from(currentUser));
	}
}