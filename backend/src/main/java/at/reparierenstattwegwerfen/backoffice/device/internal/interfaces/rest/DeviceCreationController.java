package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.creation.DeviceCreationUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateNewDeviceRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * @author Fabian Feichter
 * @since 11.10.2026
 */
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceCreationController {

	private final DeviceCreationUseCase deviceCreationUseCase;
	private final DeviceCommandRestMapper commandMapper;

	@PostMapping
	public ResponseEntity<Integer> createNewDevice(@Valid @RequestBody CreateNewDeviceRequest newDevice,
												   Actor actor) {
		Integer deviceId = deviceCreationUseCase.createDevice(commandMapper.toCommand(newDevice), actor);
		return ResponseEntity.created(URI.create("/api/devices/" + deviceId)).body(deviceId);
	}
}