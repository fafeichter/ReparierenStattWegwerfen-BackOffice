package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.grade.DeviceGradeUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceGradeResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.UpdateDeviceGradeRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

	@PutMapping("/{deviceId}/grade")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateGrade(@PathVariable Integer deviceId, @Valid @RequestBody UpdateDeviceGradeRequest request,
							Actor actor) {
		deviceGradeUseCase.updateGrade(deviceId, request.getGradeId(), actor);
	}
}