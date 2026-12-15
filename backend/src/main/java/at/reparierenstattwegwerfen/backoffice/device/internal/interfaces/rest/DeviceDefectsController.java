package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects.DeviceDefectDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceDefectsDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceDefectsRequest;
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
@RequestMapping("/api/devices/{deviceId}/defects")
@RequiredArgsConstructor
public class DeviceDefectsController {

	private final DeviceDefectDetailsUseCase defectDetailsUseCase;
	private final DeviceDetailsRestMapper mapper;
	private final DeviceCommandRestMapper commandMapper;

	@GetMapping("/")
	public DeviceDefectsDetailsResponse getDeviceDefectDetails(@PathVariable Integer deviceId) {
		return mapper.toResponse(defectDetailsUseCase.load(deviceId));
	}

	@PostMapping("/")
	public void updateDefects(@PathVariable Integer deviceId, @Valid @RequestBody DeviceDefectsRequest deviceDefects,
							  @AuthenticationPrincipal UserDetails currentUser) {
		defectDetailsUseCase.update(deviceId, commandMapper.toCommand(deviceDefects), Actors.from(currentUser));
	}

	@PostMapping("/reported/confirm")
	public void confirmReportedDefect(@PathVariable Integer deviceId, @AuthenticationPrincipal UserDetails currentUser) {
		defectDetailsUseCase.confirmReportedDefect(deviceId, Actors.from(currentUser));
	}
}