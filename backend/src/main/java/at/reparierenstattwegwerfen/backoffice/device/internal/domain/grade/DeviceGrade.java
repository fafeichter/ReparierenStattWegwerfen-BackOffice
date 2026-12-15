package at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade;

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
public class DeviceGrade implements NamedId, Sortable {

	private Integer id;
	private String tier;
	private String description;
	private Integer sortOrder;

	@Override
	public String getName() {
		return tier + " - " + description;
	}
}