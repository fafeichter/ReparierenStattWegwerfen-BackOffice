package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public abstract sealed class BusinessPartner extends AggregateRoot implements NamedId permits BusinessPartnerPerson, BusinessPartnerCompany {

	public static final BusinessPartnerId AS_GOOD_AS_NEW_ID = new BusinessPartnerId(1);

	private final Integer id;
	private final PhoneNumber telephone;
	private final EmailAddress email;
	private String firstName;
	private String lastName;
	private boolean scammer;
	private BusinessPartnerAddress address;

	protected BusinessPartner(Integer id, String firstName, String lastName, PhoneNumber telephone, EmailAddress email,
							  boolean scammer, BusinessPartnerAddress address) {
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.telephone = telephone;
		this.email = email;
		this.scammer = scammer;
		this.address = address;
	}

	@Override
	public abstract String getName();

	public BusinessPartnerId getBusinessPartnerId() {
		return BusinessPartnerId.ofNullable(id);
	}

	public void markAsScammer(Actor actor) {
		this.scammer = true;
		record(BusinessPartnerMarkedAsScammer.builder()
			.actor(actor)
			.businessPartnerId(id)
			.build());
	}

	public void unmarkAsScammer(Actor actor) {
		this.scammer = false;
		record(BusinessPartnerUnmarkedAsScammer.builder()
			.actor(actor)
			.businessPartnerId(id)
			.build());
	}

	public void applyShippingLabel(BusinessPartnerAddressFromShippingLabel label, Actor actor) {
		this.firstName = label.getFirstName();
		this.lastName = label.getLastName();
		if (address == null) {
			this.address = BusinessPartnerAddress.from(label);
		} else {
			address.applyShippingLabel(label);
		}
		recordLazily(persistedId -> BusinessPartnerNameChanged.builder()
			.actor(actor)
			.businessPartnerId(persistedId)
			.firstName(firstName)
			.lastName(lastName)
			.build());
		recordAddressChange(actor);
	}

	void recordCreation(Actor actor) {
		recordLazily(persistedId -> BusinessPartnerCreated.builder()
			.actor(actor)
			.businessPartnerId(persistedId)
			.build());
		if (address != null) {
			recordAddressChange(actor);
		}
	}

	private void recordAddressChange(Actor actor) {
		recordLazily(persistedId -> BusinessPartnerAddressChanged.builder()
			.actor(actor)
			.businessPartnerId(persistedId)
			.businessPartnerAddressId(address.getId())
			.build());
	}

	public void restorePersistedAddress(BusinessPartnerAddress persistedAddress) {
		this.address = persistedAddress;
	}
}