package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner.DeviceBusinessPartnerCompanyService;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerCompanyBuyerDto;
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
public class DeviceBusinessPartnerCompanyController {

	private final DeviceBusinessPartnerCompanyService deviceBusinessPartnerCompanyService;

	@PostMapping("/devices/{deviceId}/businesspartners/company/buyer")
	public void createBuyerBusinessPartnerCompanyForDevice(
		@PathVariable Integer deviceId,
		@Valid @RequestBody CreateBusinessPartnerCompanyBuyerDto businessPartnerCompany,
		@AuthenticationPrincipal UserDetails currentUser) {
		deviceBusinessPartnerCompanyService.createBusinessPartnerCompanyBuyerForDevice(deviceId, businessPartnerCompany,
			currentUser);
	}
}