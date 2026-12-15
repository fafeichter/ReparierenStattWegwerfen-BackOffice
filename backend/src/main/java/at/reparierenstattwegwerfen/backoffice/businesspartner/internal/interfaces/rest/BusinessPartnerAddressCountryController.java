package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.address.BusinessPartnerAddressCountryUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerAddressCountryResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.07.2026
 */
@RestController
@RequestMapping("/api/businesspartners/countries")
@RequiredArgsConstructor
public class BusinessPartnerAddressCountryController {

	private final BusinessPartnerAddressCountryUseCase businessPartnerAddressCountryUseCase;
	private final BusinessPartnerRestMapper mapper;

	@GetMapping("/")
	public List<BusinessPartnerAddressCountryResponse> getAllCountries() {
		return mapper.toCountryResponses(businessPartnerAddressCountryUseCase.getAllCountries());
	}
}