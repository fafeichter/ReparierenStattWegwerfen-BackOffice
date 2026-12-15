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

	public static final int ID_CREATED = 1;
	public static final int ID_NAME_CHANGED = 2;
	public static final int ID_ADDRESS_CHANGED = 3;
	public static final int ID_ASSIGNED_AS_SELLER = 4;
	public static final int ID_ASSIGNED_AS_BUYER = 5;
	public static final int ID_MARKED_AS_SCAMMER = 6;
	public static final int ID_UNMARKED_AS_SCAMMER = 7;
	public static final int ID_REMOVED_AS_BUYER = 8;

	Integer id;
	String name;
}