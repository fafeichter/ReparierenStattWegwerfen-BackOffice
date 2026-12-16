package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOfferedForSaleResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOrderedResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceToFinishResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceSearchRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.data.domain.Sort.Direction.DESC;

/**
 * @author Fabian Feichter
 * @since 28.09.2026
 */
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceSearchController {

	private final DeviceSearchUseCase deviceSearchUseCase;
	private final DeviceSearchRestMapper mapper;

	@GetMapping
	public Page<DeviceResponse> search(@PageableDefault(direction = DESC) Pageable page,
									   @RequestParam(defaultValue = "false") Boolean includeInactiveDevices) {
		return PageMapper.toPage(deviceSearchUseCase.search(PageMapper.toQuery(page), includeInactiveDevices)
			.map(summary -> mapper.toDeviceResponse(summary)));
	}

	@GetMapping("/ids")
	public List<Integer> findDeviceIds(@RequestParam(required = false) String serialNumber,
									   @RequestParam(required = false) String url) {
		if ((serialNumber == null) == (url == null)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Exactly one of serialNumber or url is required");
		}
		return serialNumber != null
			? deviceSearchUseCase.findDeviceIdsBySerialNumber(serialNumber)
			: deviceSearchUseCase.findDeviceIdsByUrl(url);
	}

	@GetMapping("/to-finish")
	public List<DeviceToFinishResponse> getDevicesToFinish() {
		return mapper.toToFinishResponses(deviceSearchUseCase.getDevicesToFinish());
	}

	@GetMapping("/offered-for-sale")
	public List<DeviceOfferedForSaleResponse> getDevicesOfferedForSale() {
		return mapper.toOfferedForSaleResponses(deviceSearchUseCase.getDevicesOfferedForSale());
	}

	@GetMapping("/ordered")
	public List<DeviceOrderedResponse> getDevicesOrdered() {
		return mapper.toOrderedResponses(deviceSearchUseCase.getDevicesOrdered());
	}
}