package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner.DeviceBusinessPartnerPersonUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerPersonBuyerRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 11.12.2026
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DeviceBusinessPartnerPersonController {

	private final DeviceBusinessPartnerPersonUseCase businessPartnerPersonUseCase;
	private final DeviceCommandRestMapper commandMapper;

	@PostMapping("/devices/{deviceId}/business-partners/person/buyer")
	public void createBuyerBusinessPartnerPersonForDevice(
		@PathVariable Integer deviceId,
		@Valid @RequestBody CreateBusinessPartnerPersonBuyerRequest buyerBusinessPartnerPersonForDevice,
		Actor actor) {
		businessPartnerPersonUseCase.createBuyerBusinessPartnerPersonForDevice(deviceId,
			commandMapper.toCommand(buyerBusinessPartnerPersonForDevice), actor);
	}
}