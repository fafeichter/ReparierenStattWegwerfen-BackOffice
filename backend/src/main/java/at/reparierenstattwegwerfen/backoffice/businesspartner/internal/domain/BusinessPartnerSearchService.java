package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerAddressDto;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerCompanyDto;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerDto;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerPersonDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 20.11.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerSearchService {

	private final BusinessPartnerRepository businessPartnerRepository;

	@Transactional(readOnly = true)
	public Page<BusinessPartnerDto> search(Pageable page) {
		return businessPartnerRepository.searchBusinessPartners(page)
			.map(this::toDto);
	}

	private BusinessPartnerDto toDto(BusinessPartner businessPartner) {
		return switch (businessPartner) {
			case BusinessPartnerPerson person -> BusinessPartnerPersonDto.builder()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.scammer(person.getScammer())
				.address(toAddress(person.getAddress()))
				.build();
			case BusinessPartnerCompany company -> BusinessPartnerCompanyDto.builder()
				.id(company.getId())
				.name(company.getName())
				.uid(company.getUid())
				.firstName(company.getFirstName())
				.lastName(company.getLastName())
				.scammer(company.getScammer())
				.address(toAddress(company.getAddress()))
				.build();
		};
	}

	private BusinessPartnerAddressDto toAddress(BusinessPartnerAddress address) {
		return address != null ? BusinessPartnerAddressDto
			.builder()
			.id(address.getId())
			.street(address.getStreet())
			.houseNumber(address.getHouseNumber())
			.zipCode(address.getZipCode())
			.city(address.getCity())
			.country(address.getCountry().getName())
			.build() : null;
	}
}