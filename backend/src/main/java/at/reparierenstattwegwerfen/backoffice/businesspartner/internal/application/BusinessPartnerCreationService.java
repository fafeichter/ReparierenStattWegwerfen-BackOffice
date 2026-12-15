package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application;

import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPlaceholderCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerCompany;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.creation.BusinessPartnerCreated;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Service
@RequiredArgsConstructor
@RegisterReflectionForBinding({
	CreateBusinessPartnerPersonCommand.class,
	CreateBusinessPartnerCompanyCommand.class
})
public class BusinessPartnerCreationService implements at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationService {

	private final BusinessPartnerRepository businessPartnerRepository;
	private final BusinessPartnerAddressRepository businessPartnerAddressRepository;
	private final BusinessPartnerAddressCountryRepository businessPartnerAddressCountryRepository;
	private final ApplicationEventPublisher events;

	@Transactional
	@Override
	public Integer createBusinessPartnerPlaceholder(CreateBusinessPartnerPlaceholderCommand businessPartnerPlaceholder, UserDetails actor) {
		BusinessPartner businessPartner = new BusinessPartnerPerson();
		businessPartner.setFirstName(businessPartnerPlaceholder.getFirstName());
		businessPartner.setLastName(businessPartnerPlaceholder.getLastName());

		Integer businessPartnerId = businessPartnerRepository.saveBusinessPartner(businessPartner).getId();

		BusinessPartnerCreated businessPartnerCreatedEvent = BusinessPartnerCreated.builder()
			.source(this)
			.actor(actor)
			.businessPartnerId(businessPartnerId)
			.build();
		events.publishEvent(businessPartnerCreatedEvent);

		return businessPartnerId;
	}

	@Transactional
	@Override
	public Integer createBusinessPartnerPerson(CreateBusinessPartnerPersonCommand businessPartnerPerson, UserDetails actor) {
		BusinessPartnerPerson businessPartner = new BusinessPartnerPerson();

		CreateBusinessPartnerPersonCommand.Person person = businessPartnerPerson.getPerson();
		businessPartner.setFirstName(person.getFirstName());
		businessPartner.setLastName(person.getLastName());

		CreateBusinessPartnerPersonCommand.Address address = businessPartnerPerson.getAddress();
		BusinessPartnerAddress businessPartnerAddress = new BusinessPartnerAddress();
		businessPartnerAddress.setStreet(address.getStreet());
		businessPartnerAddress.setHouseNumber(address.getHouseNumber());
		businessPartnerAddress.setZipCode(address.getZipCode());
		businessPartnerAddress.setCity(address.getCity());
		businessPartnerAddress.setStreet(address.getStreet());
		businessPartnerAddress.setCountry(businessPartnerAddressCountryRepository.getBusinessPartnerAddressCountryById(address.getCountryId()));

		return saveBusinessPartner(businessPartner, businessPartnerAddress, actor);
	}

	@Transactional
	@Override
	public Integer createBusinessPartnerCompany(CreateBusinessPartnerCompanyCommand businessPartnerCompany,
												UserDetails actor) {
		BusinessPartnerCompany businessPartner = new BusinessPartnerCompany();

		CreateBusinessPartnerCompanyCommand.ContactPerson contactPerson = businessPartnerCompany.getContactPerson();
		businessPartner.setFirstName(contactPerson.getFirstName());
		businessPartner.setLastName(contactPerson.getLastName());

		CreateBusinessPartnerCompanyCommand.Address address = businessPartnerCompany.getAddress();
		BusinessPartnerAddress businessPartnerAddress = new BusinessPartnerAddress();
		businessPartnerAddress.setStreet(address.getStreet());
		businessPartnerAddress.setHouseNumber(address.getHouseNumber());
		businessPartnerAddress.setZipCode(address.getZipCode());
		businessPartnerAddress.setCity(address.getCity());
		businessPartnerAddress.setStreet(address.getStreet());
		businessPartnerAddress.setCountry(businessPartnerAddressCountryRepository.getBusinessPartnerAddressCountryById(address.getCountryId()));

		CreateBusinessPartnerCompanyCommand.Company company = businessPartnerCompany.getCompany();
		businessPartner.setName(company.getName());
		businessPartner.setUid(company.getUid());

		return saveBusinessPartner(businessPartner, businessPartnerAddress, actor);
	}

	private Integer saveBusinessPartner(BusinessPartner businessPartner, BusinessPartnerAddress businessPartnerAddress,
										UserDetails actor) {
		businessPartnerAddress = businessPartnerAddressRepository.saveBusinessPartnerAddress(businessPartnerAddress);
		businessPartner.setAddress(businessPartnerAddress);

		Integer businessPartnerId = businessPartnerRepository.saveBusinessPartner(businessPartner).getId();

		BusinessPartnerCreated businessPartnerCreatedEvent = BusinessPartnerCreated.builder()
			.source(this)
			.actor(actor)
			.businessPartnerId(businessPartnerId)
			.build();
		BusinessPartnerAddressChanged businessPartnerAddressChangedEvent = BusinessPartnerAddressChanged.builder()
			.source(this)
			.actor(actor)
			.businessPartnerId(businessPartnerId)
			.businessPartnerAddressId(businessPartnerAddress.getId())
			.build();

		events.publishEvent(businessPartnerCreatedEvent);
		events.publishEvent(businessPartnerAddressChangedEvent);

		return businessPartnerId;
	}

	@Override
	public Integer getAsGoodAsNewBusinessPartnerId() {
		return 1;
	}
}