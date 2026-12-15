package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartnerUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBusinessPartnersResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.Actors;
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

	private final DeviceBusinessPartnerUseCase businessPartnerUseCase;
	private final DeviceDetailsRestMapper mapper;
	private final NamedIdRestMapper namedIdMapper;

	@GetMapping("/devices/businesspartners/{businessPartnerId}/")
	public DeviceBusinessPartnersResponse getDevicesOfBusinessPartner(@PathVariable Integer businessPartnerId) {
		return mapper.toResponse(businessPartnerUseCase.getDevicesOfBusinessPartner(businessPartnerId));
	}

	@PostMapping("/devices/{deviceId}/businesspartners/buyer/asgoodasnew")
	public NamedIdResponse setBuyerToAsGoodAsNew(@PathVariable Integer deviceId,
												 @AuthenticationPrincipal UserDetails currentUser) {
		return namedIdMapper.toResponse(businessPartnerUseCase.setBuyerToAsGoodAsNew(deviceId, Actors.from(currentUser)));
	}

	@DeleteMapping("/devices/{deviceId}/businesspartners/buyer")
	public void unsetBuyer(@PathVariable Integer deviceId,
						   @AuthenticationPrincipal UserDetails currentUser) {
		businessPartnerUseCase.unsetBuyer(deviceId, Actors.from(currentUser));
	}
}