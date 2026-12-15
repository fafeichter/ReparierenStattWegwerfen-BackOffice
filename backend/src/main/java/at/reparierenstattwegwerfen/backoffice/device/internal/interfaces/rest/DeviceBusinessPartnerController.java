package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner.DeviceBusinessPartnerService;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBusinesspartnerDto;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DeviceBusinessPartnerController {

	private final DeviceBusinessPartnerService businessPartnerService;

	@GetMapping("/devices/businesspartners/{businessPartnerId}/")
	public DeviceBusinesspartnerDto getDevicesOfBusinessPartner(@PathVariable Integer businessPartnerId) {
		return businessPartnerService.getDevicesOfBusinessPartner(businessPartnerId);
	}

	@PostMapping("/devices/{deviceId}/businesspartners/buyer/asgoodasnew")
	public NamedIdDto setBuyerToAsGoodAsNew(@PathVariable Integer deviceId,
											@AuthenticationPrincipal UserDetails currentUser) {
		return businessPartnerService.setBuyerToAsGoodAsNew(deviceId, currentUser);
	}

	@DeleteMapping("/devices/{deviceId}/businesspartners/buyer")
	public void unsetBuyer(@PathVariable Integer deviceId,
						   @AuthenticationPrincipal UserDetails currentUser) {
		businessPartnerService.unsetBuyer(deviceId, currentUser);
	}
}