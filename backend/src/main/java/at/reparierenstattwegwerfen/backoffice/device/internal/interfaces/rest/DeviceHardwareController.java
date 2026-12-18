package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware.DeviceHardwareUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.UpdateDeviceSerialNumberRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.UpdateHardwareConfigRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

	@PutMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateHardwareConfig(@PathVariable Integer deviceId,
									 @Valid @RequestBody UpdateHardwareConfigRequest updateHardwareConfigRequest,
									 Actor actor) {
		deviceHardwareUseCase.updateHardwareConfigOfDevice(deviceId, commandMapper.toCommand(updateHardwareConfigRequest),
			actor);
	}

	@PutMapping("/serial-number")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateSerialNumber(@PathVariable Integer deviceId,
								   @Valid @RequestBody UpdateDeviceSerialNumberRequest request, Actor actor) {
		deviceHardwareUseCase.updateSerialNumber(deviceId, request.getSerialNumber(), actor);
	}
}