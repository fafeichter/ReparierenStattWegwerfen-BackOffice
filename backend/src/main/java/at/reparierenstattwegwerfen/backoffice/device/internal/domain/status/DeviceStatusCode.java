package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
public enum DeviceStatusCode {

	CREATED,
	ARRIVED,
	IN_REPAIR,
	REPAIRED,
	OFFERED_FOR_SALE,
	SOLD,
	AVAILABLE_FOR_DISASSEMBLY,
	ARCHIVED,
	RETURNED,
	SELLER_CHANGED_MIND,
	NEVER_RECEIVED_MONEY_NOT_REFUNDED,
	NEVER_RECEIVED_MONEY_REFUNDED;

	public boolean isToFinish() {
		return this == ARRIVED || this == IN_REPAIR || this == REPAIRED;
	}
}