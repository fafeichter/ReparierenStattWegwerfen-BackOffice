package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner.BusinessPartnerSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerCompanyResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerPersonResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.data.domain.Sort.Direction.DESC;

/**
 * @author Fabian Feichter
 * @since 20.11.2026
 */
@RestController
@RequestMapping("/api/businesspartners")
@RequiredArgsConstructor
@RegisterReflectionForBinding({BusinessPartnerPersonResponse.class, BusinessPartnerCompanyResponse.class})
public class BusinessPartnerSearchController {

	private final BusinessPartnerSearchUseCase businessPartnerSearchUseCase;
	private final BusinessPartnerRestMapper mapper;

	@GetMapping("/")
	public Page<BusinessPartnerResponse> search(@PageableDefault(direction = DESC) Pageable page) {
		return mapper.toSummaryResponsePage(businessPartnerSearchUseCase.search(PageMapper.toQuery(page)));
	}
}