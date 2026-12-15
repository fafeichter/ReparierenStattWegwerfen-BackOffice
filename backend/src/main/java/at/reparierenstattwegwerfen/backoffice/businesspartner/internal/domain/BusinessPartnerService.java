package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerDetailsService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerAddressDto;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerCompanyDetailDto;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerDetailDto;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerPersonDetailDto;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 16.06.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerService implements BusinessPartnerDetailsService {

	private final BusinessPartnerRepository businessPartnerRepository;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public NamedIdDto getBusinessPartner(Integer businessPartnerId) {
		return NamedIdDto.from(businessPartnerRepository.getBusinessPartnerById(businessPartnerId));
	}

	@Transactional(readOnly = true)
	public BusinessPartnerDetailDto getBusinessPartnerDetails(Integer businessPartnerId) {
		BusinessPartner businessPartner = businessPartnerRepository.getBusinessPartnerDetails(businessPartnerId);

		return switch (businessPartner) {
			case BusinessPartnerPerson person -> BusinessPartnerPersonDetailDto.builder()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.telephone(person.getTelephone())
				.email(person.getEmail())
				.scammer(person.getScammer())
				.address(toAddress(person.getAddress()))
				.build();
			case BusinessPartnerCompany company -> BusinessPartnerCompanyDetailDto.builder()
				.id(company.getId())
				.name(company.getName())
				.uid(company.getUid())
				.firstName(company.getFirstName())
				.lastName(company.getLastName())
				.telephone(company.getTelephone())
				.email(company.getEmail())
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

	@Transactional
	public void markBusinessPartnerAsScammer(Integer businessPartnerId, UserDetails actor) {
		businessPartnerRepository.markBusinessPartnerAsScammer(businessPartnerId);

		BusinessPartnerMarkedAsScammer businessPartnerMarkedAsScammerEvent = BusinessPartnerMarkedAsScammer.builder()
			.source(this)
			.actor(actor)
			.businessPartnerId(businessPartnerId)
			.build();
		events.publishEvent(businessPartnerMarkedAsScammerEvent);
	}

	@Transactional
	public void unmarkBusinessPartnerAsScammer(Integer businessPartnerId, UserDetails actor) {
		businessPartnerRepository.unmarkBusinessPartnerAsScammer(businessPartnerId);

		BusinessPartnerUnmarkedAsScammer businessPartnerUnmarkedAsScammerEvent =
			BusinessPartnerUnmarkedAsScammer.builder()
				.source(this)
				.actor(actor)
				.businessPartnerId(businessPartnerId)
				.build();
		events.publishEvent(businessPartnerUnmarkedAsScammerEvent);
	}
}