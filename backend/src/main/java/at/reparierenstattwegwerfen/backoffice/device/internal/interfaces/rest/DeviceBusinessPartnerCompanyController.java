package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartnerCompanyUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerCompanyBuyerRequest;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceCommandRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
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

	private final DeviceBusinessPartnerCompanyUseCase deviceBusinessPartnerCompanyUseCase;
	private final DeviceCommandRestMapper commandMapper;

	@PostMapping("/devices/{deviceId}/businesspartners/company/buyer")
	public void createBuyerBusinessPartnerCompanyForDevice(
		@PathVariable Integer deviceId,
		@Valid @RequestBody CreateBusinessPartnerCompanyBuyerRequest businessPartnerCompany,
		@AuthenticationPrincipal UserDetails currentUser) {
		deviceBusinessPartnerCompanyUseCase.createBusinessPartnerCompanyBuyerForDevice(deviceId,
			commandMapper.toCommand(businessPartnerCompany), Actors.from(currentUser));
	}
}