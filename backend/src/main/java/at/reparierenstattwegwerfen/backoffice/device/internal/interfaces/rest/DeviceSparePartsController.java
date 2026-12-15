package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts.DeviceSparePartsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateDeviceSparePartRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSparePartResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
import jakarta.validation.Valid;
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
@RequestMapping("/api/devices/{deviceId}/spare-parts")
@RequiredArgsConstructor
public class DeviceSparePartsController {

	private final DeviceSparePartsUseCase deviceSparePartsUseCase;
	private final DeviceItemsRestMapper mapper;
	private final NamedIdRestMapper namedIdMapper;
	private final DeviceCommandRestMapper commandMapper;

	@GetMapping("/")
	public List<DeviceSparePartResponse> getDeviceSpareParts(@PathVariable Integer deviceId) {
		return mapper.toSparePartResponses(deviceSparePartsUseCase.load(deviceId));
	}

	@GetMapping("/available")
	public List<NamedIdResponse> getAvailableSparePartsForDevice(@PathVariable Integer deviceId) {
		return namedIdMapper.toResponses(deviceSparePartsUseCase.getAvailableSparePartsForDevice(deviceId));
	}

	@PostMapping("/")
	public void addDeviceSparePart(@PathVariable Integer deviceId,
								   @Valid @RequestBody CreateDeviceSparePartRequest newDeviceSparePart,
								   @AuthenticationPrincipal UserDetails currentUser) {
		deviceSparePartsUseCase.addDeviceSparePart(deviceId, commandMapper.toCommand(newDeviceSparePart), Actors.from(currentUser));
	}

	@DeleteMapping("/{deviceSparePartId}")
	public void deleteDeviceSparePart(@PathVariable Integer deviceId, @PathVariable Integer deviceSparePartId,
									  @AuthenticationPrincipal UserDetails currentUser) {
		deviceSparePartsUseCase.deleteDeviceSparePart(deviceId, deviceSparePartId, Actors.from(currentUser));
	}
}