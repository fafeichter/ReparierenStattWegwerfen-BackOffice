package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Sortable;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
@Setter
public class DeviceTag implements NamedId, Sortable {

	private Integer id;
	private String name;
	private Integer sortOrder;
}