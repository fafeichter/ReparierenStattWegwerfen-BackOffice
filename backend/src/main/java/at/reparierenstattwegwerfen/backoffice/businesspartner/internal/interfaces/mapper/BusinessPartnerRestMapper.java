package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.activity.BusinessPartnerActivityDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.address.BusinessPartnerAddressCountryDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerAddressDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerSummary;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface BusinessPartnerRestMapper {

	BusinessPartnerAddressResponse toAddressResponse(BusinessPartnerAddressDetails address);

	BusinessPartnerActivityResponse toActivityResponse(BusinessPartnerActivityDetails activity);

	List<BusinessPartnerActivityResponse> toActivityResponses(List<BusinessPartnerActivityDetails> activities);

	List<BusinessPartnerAddressCountryResponse> toCountryResponses(List<BusinessPartnerAddressCountryDetails> countries);

	default BusinessPartnerDetailResponse toDetailResponse(BusinessPartnerDetails details) {
		return switch (details) {
			case BusinessPartnerDetails.Person person -> BusinessPartnerPersonDetailResponse.builder()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.telephone(person.getTelephone())
				.email(person.getEmail())
				.scammer(person.getScammer())
				.address(toAddressResponse(person.getAddress()))
				.build();
			case BusinessPartnerDetails.Company company -> BusinessPartnerCompanyDetailResponse.builder()
				.id(company.getId())
				.name(company.getName())
				.uid(company.getUid())
				.firstName(company.getFirstName())
				.lastName(company.getLastName())
				.telephone(company.getTelephone())
				.email(company.getEmail())
				.scammer(company.getScammer())
				.address(toAddressResponse(company.getAddress()))
				.build();
		};
	}

	default BusinessPartnerResponse toSummaryResponse(BusinessPartnerSummary summary) {
		return switch (summary) {
			case BusinessPartnerSummary.Person person -> BusinessPartnerPersonResponse.builder()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.scammer(person.getScammer())
				.address(toAddressResponse(person.getAddress()))
				.build();
			case BusinessPartnerSummary.Company company -> BusinessPartnerCompanyResponse.builder()
				.id(company.getId())
				.name(company.getName())
				.uid(company.getUid())
				.firstName(company.getFirstName())
				.lastName(company.getLastName())
				.scammer(company.getScammer())
				.address(toAddressResponse(company.getAddress()))
				.build();
		};
	}

	default Page<BusinessPartnerResponse> toSummaryResponsePage(PageResult<BusinessPartnerSummary> page) {
		return PageMapper.toPage(page.map(this::toSummaryResponse));
	}
}