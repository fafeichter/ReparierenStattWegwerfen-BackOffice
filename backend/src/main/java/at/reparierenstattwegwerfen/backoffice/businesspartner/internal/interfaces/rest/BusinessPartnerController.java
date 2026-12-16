package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerCompanyDetailResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerDetailResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerPersonDetailResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 16.06.2026
 */
@RestController
@RequestMapping("/api/business-partners")
@RequiredArgsConstructor
@RegisterReflectionForBinding({BusinessPartnerPersonDetailResponse.class, BusinessPartnerCompanyDetailResponse.class})
public class BusinessPartnerController {

	private final BusinessPartnerUseCase businessPartnerUseCase;
	private final BusinessPartnerRestMapper mapper;

	@GetMapping("/{businessPartnerId}")
	public BusinessPartnerDetailResponse getBusinessPartnerDetails(@PathVariable Integer businessPartnerId) {
		return mapper.toDetailResponse(businessPartnerUseCase.getDetails(businessPartnerId));
	}

	@PutMapping("/{businessPartnerId}/scammer-flag")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void markBusinessPartnerAsScammer(@PathVariable Integer businessPartnerId,
											 Actor actor) {
		businessPartnerUseCase.markAsScammer(businessPartnerId, actor);
	}

	@DeleteMapping("/{businessPartnerId}/scammer-flag")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unmarkBusinessPartnerAsScammer(@PathVariable Integer businessPartnerId,
											   Actor actor) {
		businessPartnerUseCase.unmarkAsScammer(businessPartnerId, actor);
	}
}