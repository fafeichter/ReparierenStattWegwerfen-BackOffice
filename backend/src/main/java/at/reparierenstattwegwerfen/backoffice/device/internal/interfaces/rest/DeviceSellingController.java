package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 30.10.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/selling")
@RequiredArgsConstructor
public class DeviceSellingController {

	private final DeviceSellingUseCase deviceSellingUseCase;
	private final DeviceDetailsRestMapper mapper;
	private final DeviceCommandRestMapper commandMapper;

	@PutMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void setSellingDetails(@PathVariable Integer deviceId,
								  @Valid @RequestBody DeviceSellingRequest deviceSellingRequest,
								  Actor actor) {
		deviceSellingUseCase.setSellingDetails(deviceId, commandMapper.toCommand(deviceSellingRequest), actor);
	}

	@GetMapping
	public DeviceSellingDetailsResponse getDeviceSellingDetails(@PathVariable Integer deviceId) {
		return mapper.toResponse(deviceSellingUseCase.getDeviceSellingDetails(deviceId));
	}
}