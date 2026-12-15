package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.activity.BusinessPartnerActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerActivityResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 16.06.2026
 */
@RestController
@RequestMapping("/api/businesspartners/{businessPartnerId}/activities")
@RequiredArgsConstructor
public class BusinessPartnerActivityController {

	private final BusinessPartnerActivityUseCase businessPartnerActivityUseCase;
	private final BusinessPartnerRestMapper mapper;

	@GetMapping("/")
	public List<BusinessPartnerActivityResponse> getActivities(@PathVariable Integer businessPartnerId) {
		return mapper.toActivityResponses(
			businessPartnerActivityUseCase.getActivitiesForBusinessPartner(businessPartnerId));
	}
}