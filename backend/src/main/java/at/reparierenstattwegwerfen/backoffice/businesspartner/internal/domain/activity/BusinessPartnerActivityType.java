package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class BusinessPartnerActivityType implements NamedId {

	Integer id;
	String name;
	BusinessPartnerActivityTypeCode code;
}