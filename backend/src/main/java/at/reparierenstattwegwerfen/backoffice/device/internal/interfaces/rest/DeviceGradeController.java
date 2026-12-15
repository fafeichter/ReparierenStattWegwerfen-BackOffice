package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade.DeviceGradeUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceGradeResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceGradeController {

	private final DeviceGradeUseCase deviceGradeUseCase;
	private final DeviceItemsRestMapper mapper;

	@GetMapping("/grades")
	public List<DeviceGradeResponse> getAllGrades() {
		return mapper.toGradeResponses(deviceGradeUseCase.getAllGrades());
	}

	@PostMapping("/{deviceId}/grade")
	public void updateGrade(@PathVariable Integer deviceId, @RequestBody Integer newGradeId,
							@AuthenticationPrincipal UserDetails currentUser) {
		deviceGradeUseCase.updateGrade(deviceId, newGradeId, Actors.from(currentUser));
	}
}