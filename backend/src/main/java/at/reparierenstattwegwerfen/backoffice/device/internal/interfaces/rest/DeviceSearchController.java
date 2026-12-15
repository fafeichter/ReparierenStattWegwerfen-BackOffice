package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.DeviceSearchUseCase;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

	@GetMapping("/lookup-serial-number")
	public List<Integer> findDeviceIdsBySerialNumber(@RequestParam String serialNumber) {
		return deviceSearchUseCase.findDeviceIdsBySerialNumber(serialNumber);
	}

	@GetMapping("/lookup-url")
	public List<Integer> findDeviceIdsByUrl(@RequestParam String url) {
		return deviceSearchUseCase.findDeviceIdsByUrl(url);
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