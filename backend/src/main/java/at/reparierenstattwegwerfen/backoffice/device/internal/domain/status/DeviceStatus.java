package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Sortable;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class DeviceStatus implements NamedId, Sortable {

	public static final int ID_CREATED = 1;
	public static final int ID_ARRIVED = 2;
	public static final int ID_IN_REPAIR = 3;
	public static final int ID_REPAIRED = 4;
	public static final int ID_OFFERED_FOR_SALE = 5;
	public static final int ID_SOLD = 6;
	public static final int ID_ARCHIVED = 8;

	private static final Set<Integer> TO_FINISH_STATUS_IDS = Set.of(ID_ARRIVED, ID_IN_REPAIR, ID_REPAIRED);

	private final Integer id;
	private final String name;
	private final Boolean isEndstatus;
	private final Integer sortOrder;
	private final DeviceStatusClassification deviceStatusClassification;

	@Builder(builderMethodName = "reconstitute")
	private DeviceStatus(Integer id, String name, Boolean isEndstatus, Integer sortOrder,
						 DeviceStatusClassification deviceStatusClassification) {
		this.id = id;
		this.name = name;
		this.isEndstatus = isEndstatus;
		this.sortOrder = sortOrder;
		this.deviceStatusClassification = deviceStatusClassification;
	}

	public static boolean isToFinish(Integer statusId) {
		return statusId != null && TO_FINISH_STATUS_IDS.contains(statusId);
	}
}