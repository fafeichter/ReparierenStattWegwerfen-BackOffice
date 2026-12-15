package at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Sortable;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class DeviceGrade implements NamedId, Sortable {

	private final Integer id;
	private final String tier;
	private final String description;
	private final Integer sortOrder;

	@Builder(builderMethodName = "reconstitute")
	private DeviceGrade(Integer id, String tier, String description, Integer sortOrder) {
		this.id = id;
		this.tier = tier;
		this.description = description;
		this.sortOrder = sortOrder;
	}

	@Override
	public String getName() {
		return tier + " - " + description;
	}
}