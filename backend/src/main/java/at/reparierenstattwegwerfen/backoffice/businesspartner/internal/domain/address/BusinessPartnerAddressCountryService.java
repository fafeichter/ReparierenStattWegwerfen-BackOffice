package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerAddressCountryDto;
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
public class BusinessPartnerAddressCountryService {

	private final BusinessPartnerAddressCountryRepository addressCountryRepository;

	@Transactional(readOnly = true)
	public List<BusinessPartnerAddressCountryDto> getAllCountries() {
		return addressCountryRepository.getAllBusinessPartnerAddressCountries()
			.stream()
			.map(address -> BusinessPartnerAddressCountryDto.builder()
				.id(address.getId())
				.name(address.getName())
				.code(address.getCode())
				.build())
			.toList();
	}
}