package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingAccessoriesUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingAccessoriesRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingAccessoriesResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 08.07.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/selling-accessories")
@RequiredArgsConstructor
public class DeviceSellingAccessoriesController {

	private final DeviceSellingAccessoriesUseCase sellingAccessoriesUseCase;
	private final DeviceDetailsRestMapper mapper;
	private final DeviceCommandRestMapper commandMapper;

	@GetMapping("/")
	public DeviceSellingAccessoriesResponse getSellingAccessories(@PathVariable Integer deviceId) {
		return mapper.toResponse(sellingAccessoriesUseCase.getSellingAccessoriesForDevice(deviceId));
	}

	@PostMapping("/")
	public void updateSellingAccessories(@PathVariable Integer deviceId,
										 @Valid @RequestBody DeviceSellingAccessoriesRequest accessoriesRequest,
										 @AuthenticationPrincipal UserDetails currentUser) {
		sellingAccessoriesUseCase.updateSellingAccessories(deviceId, commandMapper.toCommand(accessoriesRequest),
			Actors.from(currentUser));
	}
}