package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceActivityResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceLastActivityResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceActivityRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.data.domain.Sort.Direction.DESC;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceActivityController {

	private final DeviceActivityUseCase deviceActivityUseCase;
	private final DeviceActivityRestMapper mapper;

	@GetMapping("/{deviceId}/activities")
	public List<DeviceActivityResponse> getActivitiesForDevice(@PathVariable Integer deviceId) {
		return mapper.toResponses(deviceActivityUseCase.getActivitiesForDevice(deviceId));
	}

	@GetMapping("/activities")
	public List<DeviceLastActivityResponse> getLastActivities(@PageableDefault(size = 5, direction = DESC) Pageable page) {
		return mapper.toLastActivityResponses(deviceActivityUseCase.getLastActivities(PageMapper.toQuery(page)));
	}
}