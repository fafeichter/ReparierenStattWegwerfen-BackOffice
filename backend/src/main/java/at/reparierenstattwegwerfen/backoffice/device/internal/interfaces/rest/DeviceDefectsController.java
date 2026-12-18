package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.defects.DeviceDefectDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceDefectsDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceDefectsRequest;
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
@RequestMapping("/api/devices/{deviceId}/defects")
@RequiredArgsConstructor
public class DeviceDefectsController {

	private final DeviceDefectDetailsUseCase defectDetailsUseCase;
	private final DeviceDetailsRestMapper mapper;
	private final DeviceCommandRestMapper commandMapper;

	@GetMapping
	public DeviceDefectsDetailsResponse getDeviceDefectDetails(@PathVariable Integer deviceId) {
		return mapper.toResponse(defectDetailsUseCase.load(deviceId));
	}

	@PutMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateDefects(@PathVariable Integer deviceId, @Valid @RequestBody DeviceDefectsRequest deviceDefects,
							  Actor actor) {
		defectDetailsUseCase.update(deviceId, commandMapper.toCommand(deviceDefects), actor);
	}

	@PostMapping("/reported/confirmation")
	public void confirmReportedDefect(@PathVariable Integer deviceId, Actor actor) {
		defectDetailsUseCase.confirmReportedDefect(deviceId, actor);
	}
}