package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details.DeviceBaseDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBaseDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

	private final DeviceBaseDetailsUseCase deviceBaseDetailsUseCase;
	private final DeviceDetailsRestMapper mapper;

	@GetMapping("/{deviceId}")
	public DeviceBaseDetailsResponse getDeviceBaseDetails(@PathVariable Integer deviceId) {
		return mapper.toResponse(deviceBaseDetailsUseCase.getDeviceBaseDetails(deviceId));
	}

	@GetMapping("/")
	public List<Integer> getDeviceIdsWithUrl(@RequestParam String deviceUrl) {
		return deviceBaseDetailsUseCase.getDeviceIdsWithUrl(deviceUrl);
	}
}