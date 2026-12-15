package at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class SparePart implements NamedId {

	private final Integer id;
	private final String name;
	private final Integer sortOrder;
}