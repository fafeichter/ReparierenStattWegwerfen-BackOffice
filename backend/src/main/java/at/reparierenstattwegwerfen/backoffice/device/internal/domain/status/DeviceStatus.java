package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Sortable;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
@Setter
public class DeviceStatus implements NamedId, Sortable {

	private Integer id;
	private String name;
	private Boolean isEndstatus;
	private Integer sortOrder;
	private DeviceStatusClassification deviceStatusClassification;

	public static Set<Integer> getToFinishStatusIds() {
		return Set.of(2, 3, 4);
	}
}