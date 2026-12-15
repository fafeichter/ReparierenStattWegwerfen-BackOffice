package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@Getter
@Setter
public class BusinessPartnerActivityType implements NamedId {
	private Integer id;
	private String name;
}