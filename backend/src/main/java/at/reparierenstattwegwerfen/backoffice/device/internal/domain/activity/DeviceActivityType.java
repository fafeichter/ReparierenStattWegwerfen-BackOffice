package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class DeviceActivityType implements NamedId {

	public static final int ID_DEVICE_CREATED = 1;
	public static final int ID_STATUS_CHANGED = 2;
	public static final int ID_BATTERY_STATUS_CHANGED = 3;
	public static final int ID_GRADE_CHANGED = 4;
	public static final int ID_TAG_ADDED = 5;
	public static final int ID_TAG_REMOVED = 6;
	public static final int ID_APPLE_SILICON_CHANGED = 7;
	public static final int ID_UNIFIED_MEMORY_CHANGED = 8;
	public static final int ID_STORAGE_CHANGED = 9;
	public static final int ID_COLOR_CHANGED = 10;
	public static final int ID_SERIAL_NUMBER_CHANGED = 11;
	public static final int ID_REPORTED_DEFECT_CHANGED = 12;
	public static final int ID_CORRECTED_DEFECT_CHANGED = 13;
	public static final int ID_BUYING_DATE_CHANGED = 14;
	public static final int ID_SELLING_DATE_CHANGED = 15;
	public static final int ID_NOTE_ADDED = 16;
	public static final int ID_NOTE_DELETED = 17;
	public static final int ID_SPARE_PART_ADDED = 18;
	public static final int ID_SPARE_PART_DELETED = 19;
	public static final int ID_SELLER_ASSIGNED = 20;
	public static final int ID_BUYER_ASSIGNED = 21;
	public static final int ID_REPORTED_DEFECT_CONFIRMED = 22;
	public static final int ID_REPORTED_DEFECT_NOT_CONFIRMED = 23;
	public static final int ID_INVOICE_NUMBER_ASSIGNED = 24;
	public static final int ID_SELLING_PRICE_CHANGED = 25;
	public static final int ID_NOTE_EDITED = 26;
	public static final int ID_BATTERY_HEALTH_CHANGED = 27;
	public static final int ID_ACCESSORIES_CHANGED = 28;
	public static final int ID_BUYER_REMOVED = 29;

	private final Integer id;
	private final String name;

	@Builder(builderMethodName = "reconstitute")
	private DeviceActivityType(Integer id, String name) {
		this.id = id;
		this.name = name;
	}
}