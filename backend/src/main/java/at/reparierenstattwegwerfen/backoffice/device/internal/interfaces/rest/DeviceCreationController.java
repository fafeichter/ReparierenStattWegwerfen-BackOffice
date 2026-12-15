package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.creation.DeviceCreationUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateNewDeviceRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

	@PostMapping("/")
	public Integer createNewDevice(@Valid @RequestBody CreateNewDeviceRequest newDevice,
								   @AuthenticationPrincipal UserDetails currentUser) {
		return deviceCreationUseCase.createDevice(commandMapper.toCommand(newDevice), Actors.from(currentUser));
	}
}