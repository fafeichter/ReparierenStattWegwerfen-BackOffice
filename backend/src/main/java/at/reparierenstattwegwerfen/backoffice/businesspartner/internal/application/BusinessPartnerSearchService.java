package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerAddressDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerSummary;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerCompany;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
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
public class BusinessPartnerSearchService implements BusinessPartnerSearchUseCase {

	private final BusinessPartnerRepository businessPartnerRepository;

	@Transactional(readOnly = true)
	@Override
	public Page<BusinessPartnerSummary> search(Pageable page) {
		return businessPartnerRepository.searchBusinessPartners(page)
			.map(this::toSummary);
	}

	private BusinessPartnerSummary toSummary(BusinessPartner businessPartner) {
		return switch (businessPartner) {
			case BusinessPartnerPerson person -> BusinessPartnerSummary.Person.builder()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.scammer(person.getScammer())
				.address(toAddress(person.getAddress()))
				.build();
			case BusinessPartnerCompany company -> BusinessPartnerSummary.Company.builder()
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

	private BusinessPartnerAddressDetails toAddress(BusinessPartnerAddress address) {
		return address != null ? BusinessPartnerAddressDetails.builder()
			.id(address.getId())
			.street(address.getStreet())
			.houseNumber(address.getHouseNumber())
			.zipCode(address.getZipCode())
			.city(address.getCity())
			.country(address.getCountry().getName())
			.build() : null;
	}
}