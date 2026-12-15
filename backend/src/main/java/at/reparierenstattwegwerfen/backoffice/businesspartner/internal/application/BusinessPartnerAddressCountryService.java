package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerAddressCountryDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerAddressCountryUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.07.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerAddressCountryService implements BusinessPartnerAddressCountryUseCase {

	private final BusinessPartnerAddressCountryRepository addressCountryRepository;

	@Transactional(readOnly = true)
	@Override
	public List<BusinessPartnerAddressCountryDetails> getAllCountries() {
		return addressCountryRepository.getAllBusinessPartnerAddressCountries()
			.stream()
			.map(country -> BusinessPartnerAddressCountryDetails.builder()
				.id(country.getId())
				.name(country.getName())
				.code(country.getCode())
				.build())
			.toList();
	}
}