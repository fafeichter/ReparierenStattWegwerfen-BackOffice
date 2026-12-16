package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner.DeviceBusinessPartnerUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBusinessPartnersResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

	@GetMapping("/business-partners/{businessPartnerId}/devices")
	public DeviceBusinessPartnersResponse getDevicesOfBusinessPartner(@PathVariable Integer businessPartnerId) {
		return mapper.toResponse(businessPartnerUseCase.getDevicesOfBusinessPartner(businessPartnerId));
	}

	@PostMapping("/devices/{deviceId}/business-partners/buyer/as-good-as-new")
	public NamedIdResponse setBuyerToAsGoodAsNew(@PathVariable Integer deviceId,
												 Actor actor) {
		return namedIdMapper.toResponse(businessPartnerUseCase.setBuyerToAsGoodAsNew(deviceId, actor));
	}

	@DeleteMapping("/devices/{deviceId}/business-partners/buyer")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unsetBuyer(@PathVariable Integer deviceId,
						   Actor actor) {
		businessPartnerUseCase.unsetBuyer(deviceId, actor);
	}
}