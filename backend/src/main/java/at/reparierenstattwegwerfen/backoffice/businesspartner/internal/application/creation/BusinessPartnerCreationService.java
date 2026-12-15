package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.creation;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPlaceholderCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.BusinessPartnerEventPublisher;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerCompany;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Service
@RequiredArgsConstructor
@RegisterReflectionForBinding({
	CreateBusinessPartnerPersonCommand.class,
	CreateBusinessPartnerCompanyCommand.class
})
public class BusinessPartnerCreationService implements BusinessPartnerCreationApi {

	private final BusinessPartnerRepository businessPartnerRepository;
	private final BusinessPartnerAddressCountryRepository businessPartnerAddressCountryRepository;
	private final BusinessPartnerEventPublisher eventPublisher;

	@Transactional
	@Override
	public Integer createBusinessPartnerPlaceholder(CreateBusinessPartnerPlaceholderCommand command, Actor actor) {
		return persist(BusinessPartnerPerson.createPlaceholder(command.getFirstName(), command.getLastName()), actor);
	}

	@Transactional
	@Override
	public Integer createBusinessPartnerPerson(CreateBusinessPartnerPersonCommand command, Actor actor) {
		CreateBusinessPartnerPersonCommand.Person person = command.getPerson();
		CreateBusinessPartnerPersonCommand.Address address = command.getAddress();

		BusinessPartnerPerson businessPartner = BusinessPartnerPerson.create(
			person.getFirstName(),
			person.getLastName(),
			createAddress(address.getStreet(), address.getHouseNumber(), address.getZipCode(), address.getCity(),
				address.getCountryId())
		);

		return persist(businessPartner, actor);
	}

	@Transactional
	@Override
	public Integer createBusinessPartnerCompany(CreateBusinessPartnerCompanyCommand command, Actor actor) {
		CreateBusinessPartnerCompanyCommand.Company company = command.getCompany();
		CreateBusinessPartnerCompanyCommand.ContactPerson contactPerson = command.getContactPerson();
		CreateBusinessPartnerCompanyCommand.Address address = command.getAddress();

		BusinessPartnerCompany businessPartner = BusinessPartnerCompany.create(
			company.getName(),
			company.getUid(),
			contactPerson.getFirstName(),
			contactPerson.getLastName(),
			createAddress(address.getStreet(), address.getHouseNumber(), address.getZipCode(), address.getCity(),
				address.getCountryId())
		);

		return persist(businessPartner, actor);
	}

	@Override
	public Integer getAsGoodAsNewBusinessPartnerId() {
		return BusinessPartner.AS_GOOD_AS_NEW_ID;
	}

	private BusinessPartnerAddress createAddress(String street, String houseNumber, String zipCode, String city,
												 Integer countryId) {
		return BusinessPartnerAddress.create(street, houseNumber, zipCode, city,
			businessPartnerAddressCountryRepository.getById(countryId));
	}

	private Integer persist(BusinessPartner newBusinessPartner, Actor actor) {
		BusinessPartner saved = businessPartnerRepository.save(newBusinessPartner);
		saved.recordCreation(actor);
		eventPublisher.publishPendingEvents(saved);

		return saved.getId();
	}
}