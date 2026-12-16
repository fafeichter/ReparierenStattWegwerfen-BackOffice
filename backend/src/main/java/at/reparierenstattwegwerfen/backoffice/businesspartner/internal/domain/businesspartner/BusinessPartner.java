package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public abstract sealed class BusinessPartner extends AggregateRoot implements NamedId permits BusinessPartnerPerson, BusinessPartnerCompany {

	public static final Integer AS_GOOD_AS_NEW_ID = 1;

	private final Integer id;
	private String firstName;
	private String lastName;
	private final String telephone;
	private final String email;
	private Boolean scammer;
	private BusinessPartnerAddress address;

	protected BusinessPartner(Integer id, String firstName, String lastName, String telephone, String email,
							  Boolean scammer, BusinessPartnerAddress address) {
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

	public void markAsScammer(Actor actor) {
		this.scammer = Boolean.TRUE;
		record(BusinessPartnerMarkedAsScammer.builder()
			.actor(actor)
			.businessPartnerId(id)
			.build());
	}

	public void unmarkAsScammer(Actor actor) {
		this.scammer = Boolean.FALSE;
		record(BusinessPartnerUnmarkedAsScammer.builder()
			.actor(actor)
			.businessPartnerId(id)
			.build());
	}

	public void applyShippingLabel(BusinessPartnerAddressFromShippingLabel label) {
		this.firstName = label.getFirstName();
		this.lastName = label.getLastName();
		if (address == null) {
			this.address = BusinessPartnerAddress.from(label);
		} else {
			address.applyShippingLabel(label);
		}
	}

	public void recordCreation(Actor actor) {
		record(BusinessPartnerCreated.builder()
			.actor(actor)
			.businessPartnerId(id)
			.build());
		if (address != null) {
			recordAddressChange(actor);
		}
	}

	public void recordShippingLabelApplied(Actor actor) {
		record(BusinessPartnerNameChanged.builder()
			.actor(actor)
			.businessPartnerId(id)
			.firstName(firstName)
			.lastName(lastName)
			.build());
		recordAddressChange(actor);
	}

	private void recordAddressChange(Actor actor) {
		record(BusinessPartnerAddressChanged.builder()
			.actor(actor)
			.businessPartnerId(id)
			.businessPartnerAddressId(address.getId())
			.build());
	}
}