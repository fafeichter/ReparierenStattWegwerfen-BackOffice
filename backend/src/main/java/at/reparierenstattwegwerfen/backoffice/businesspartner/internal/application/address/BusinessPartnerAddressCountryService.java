package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.address;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerAddressCountryService implements BusinessPartnerAddressCountryUseCase {

	private final BusinessPartnerAddressCountryRepository addressCountryRepository;

	@Transactional(readOnly = true)
	@Override
	public List<BusinessPartnerAddressCountryDetails> getAllCountries() {
		return addressCountryRepository.getAll()
			.stream()
			.map(country -> BusinessPartnerAddressCountryDetails.builder()
				.id(country.getId())
				.name(country.getName())
				.code(country.getCode())
				.build())
			.toList();
	}
}