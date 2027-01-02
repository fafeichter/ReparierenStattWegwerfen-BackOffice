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

	BusinessPartnerPersonDetailResponse toPersonDetailResponse(BusinessPartnerDetails.Person person);

	BusinessPartnerCompanyDetailResponse toCompanyDetailResponse(BusinessPartnerDetails.Company company);

	default BusinessPartnerDetailResponse toDetailResponse(BusinessPartnerDetails details) {
		return switch (details) {
			case BusinessPartnerDetails.Person person -> toPersonDetailResponse(person);
			case BusinessPartnerDetails.Company company -> toCompanyDetailResponse(company);
		};
	}

	BusinessPartnerPersonResponse toPersonSummaryResponse(BusinessPartnerSummary.Person person);

	BusinessPartnerCompanyResponse toCompanySummaryResponse(BusinessPartnerSummary.Company company);

	default BusinessPartnerResponse toSummaryResponse(BusinessPartnerSummary summary) {
		return switch (summary) {
			case BusinessPartnerSummary.Person person -> toPersonSummaryResponse(person);
			case BusinessPartnerSummary.Company company -> toCompanySummaryResponse(company);
		};
	}

	default Page<BusinessPartnerResponse> toSummaryResponsePage(PageResult<BusinessPartnerSummary> page) {
		return PageMapper.toPage(page.map(this::toSummaryResponse));
	}
}