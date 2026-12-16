package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerCompany;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerPerson;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Component
class BusinessPartnerDetailsMapper {

	BusinessPartnerDetails toDetails(BusinessPartner businessPartner) {
		return switch (businessPartner) {
			case BusinessPartnerPerson person -> BusinessPartnerDetails.Person.builder()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.telephone(person.getTelephone())
				.email(person.getEmail())
				.scammer(person.getScammer())
				.address(toAddressDetails(person.getAddress()))
				.build();
			case BusinessPartnerCompany company -> BusinessPartnerDetails.Company.builder()
				.id(company.getId())
				.name(company.getName())
				.uid(company.getUid())
				.firstName(company.getFirstName())
				.lastName(company.getLastName())
				.telephone(company.getTelephone())
				.email(company.getEmail())
				.scammer(company.getScammer())
				.address(toAddressDetails(company.getAddress()))
				.build();
		};
	}

	BusinessPartnerSummary toSummary(BusinessPartner businessPartner) {
		return switch (businessPartner) {
			case BusinessPartnerPerson person -> BusinessPartnerSummary.Person.builder()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.scammer(person.getScammer())
				.address(toAddressDetails(person.getAddress()))
				.build();
			case BusinessPartnerCompany company -> BusinessPartnerSummary.Company.builder()
				.id(company.getId())
				.name(company.getName())
				.uid(company.getUid())
				.firstName(company.getFirstName())
				.lastName(company.getLastName())
				.scammer(company.getScammer())
				.address(toAddressDetails(company.getAddress()))
				.build();
		};
	}

	private BusinessPartnerAddressDetails toAddressDetails(BusinessPartnerAddress address) {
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