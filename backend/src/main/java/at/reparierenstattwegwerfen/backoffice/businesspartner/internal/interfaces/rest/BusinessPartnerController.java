package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerCompanyDetailResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerDetailResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerPersonDetailResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author Fabian Feichter
 * @since 16.06.2026
 */
@RestController
@RequestMapping("/api/businesspartners")
@RequiredArgsConstructor
@RegisterReflectionForBinding({BusinessPartnerPersonDetailResponse.class, BusinessPartnerCompanyDetailResponse.class})
public class BusinessPartnerController {

	private final BusinessPartnerUseCase businessPartnerUseCase;
	private final BusinessPartnerRestMapper mapper;

	@GetMapping("/{businessPartnerId}")
	public BusinessPartnerDetailResponse getBusinessPartnerDetails(@PathVariable Integer businessPartnerId) {
		return mapper.toDetailResponse(businessPartnerUseCase.getBusinessPartnerDetails(businessPartnerId));
	}

	@PutMapping("/{businessPartnerId}/scammer-flag")
	public void markBusinessPartnerAsScammer(@PathVariable Integer businessPartnerId,
											 @AuthenticationPrincipal UserDetails currentUser) {
		businessPartnerUseCase.markBusinessPartnerAsScammer(businessPartnerId, currentUser);
	}

	@DeleteMapping("/{businessPartnerId}/scammer-flag")
	public void unmarkBusinessPartnerAsScammer(@PathVariable Integer businessPartnerId,
											   @AuthenticationPrincipal UserDetails currentUser) {
		businessPartnerUseCase.unmarkBusinessPartnerAsScammer(businessPartnerId, currentUser);
	}
}