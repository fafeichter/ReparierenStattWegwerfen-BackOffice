package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public abstract sealed class BusinessPartner implements NamedId permits BusinessPartnerPerson, BusinessPartnerCompany {

	public static final Integer AS_GOOD_AS_NEW_ID = 1;

	private final Integer id;
	private String firstName;
	private String lastName;
	private final String telephone;
	private final String email;
	private Boolean scammer;
	private BusinessPartnerAddress address;

	@Getter(AccessLevel.NONE)
	private final List<DomainEvent> domainEvents = new ArrayList<>();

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
		domainEvents.add(BusinessPartnerMarkedAsScammer.builder()
			.actor(actor)
			.businessPartnerId(id)
			.build());
	}

	public void unmarkAsScammer(Actor actor) {
		this.scammer = Boolean.FALSE;
		domainEvents.add(BusinessPartnerUnmarkedAsScammer.builder()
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
		domainEvents.add(BusinessPartnerCreated.builder()
			.actor(actor)
			.businessPartnerId(id)
			.build());
		if (address != null) {
			recordAddressChange(actor);
		}
	}

	public void recordShippingLabelApplied(Actor actor) {
		domainEvents.add(BusinessPartnerNameChanged.builder()
			.actor(actor)
			.businessPartnerId(id)
			.firstName(firstName)
			.lastName(lastName)
			.build());
		recordAddressChange(actor);
	}

	public List<DomainEvent> pullDomainEvents() {
		List<DomainEvent> pulled = List.copyOf(domainEvents);
		domainEvents.clear();
		return pulled;
	}

	private void recordAddressChange(Actor actor) {
		domainEvents.add(BusinessPartnerAddressChanged.builder()
			.actor(actor)
			.businessPartnerId(id)
			.businessPartnerAddressId(address.getId())
			.build());
	}
}