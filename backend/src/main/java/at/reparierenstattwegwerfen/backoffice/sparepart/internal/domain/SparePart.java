package at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
@Setter
public class SparePart implements NamedId {

	private Integer id;
	private String name;
	private Integer sortOrder;
}