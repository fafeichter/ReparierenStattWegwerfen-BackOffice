package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner.DeviceBusinessPartnerPersonService;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerPersonBuyerDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 11.12.2026
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DeviceBusinessPartnerPersonController {

	private final DeviceBusinessPartnerPersonService businessPartnerPersonService;

	@PostMapping("/devices/{deviceId}/businesspartners/person/buyer")
	public void createBuyerBusinessPartnerPersonForDevice(
		@PathVariable Integer deviceId,
		@Valid @RequestBody CreateBusinessPartnerPersonBuyerDto buyerBusinessPartnerPersonForDevice,
		@AuthenticationPrincipal UserDetails currentUser) {
		businessPartnerPersonService.createBuyerBusinessPartnerPersonForDevice(deviceId,
			buyerBusinessPartnerPersonForDevice, currentUser);
	}
}