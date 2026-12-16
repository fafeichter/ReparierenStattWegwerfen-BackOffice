package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingAccessoriesUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingAccessoriesRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingAccessoriesResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

	@GetMapping
	public DeviceSellingAccessoriesResponse getSellingAccessories(@PathVariable Integer deviceId) {
		return mapper.toResponse(sellingAccessoriesUseCase.getSellingAccessoriesForDevice(deviceId));
	}

	@PutMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateSellingAccessories(@PathVariable Integer deviceId,
										 @Valid @RequestBody DeviceSellingAccessoriesRequest accessoriesRequest,
										 Actor actor) {
		sellingAccessoriesUseCase.updateSellingAccessories(deviceId, commandMapper.toCommand(accessoriesRequest),
			actor);
	}
}