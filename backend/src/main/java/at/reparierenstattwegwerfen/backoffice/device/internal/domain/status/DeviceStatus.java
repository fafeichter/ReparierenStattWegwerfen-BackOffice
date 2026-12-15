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

	public static final int ID_CREATED = 1;
	public static final int ID_ARRIVED = 2;
	public static final int ID_IN_REPAIR = 3;
	public static final int ID_REPAIRED = 4;
	public static final int ID_OFFERED_FOR_SALE = 5;
	public static final int ID_SOLD = 6;
	public static final int ID_ARCHIVED = 8;

	private Integer id;
	private String name;
	private Boolean isEndstatus;
	private Integer sortOrder;
	private DeviceStatusClassification deviceStatusClassification;

	public static Set<Integer> getToFinishStatusIds() {
		return Set.of(ID_ARRIVED, ID_IN_REPAIR, ID_REPAIRED);
	}
}