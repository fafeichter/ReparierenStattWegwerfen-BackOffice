package at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public enum DefectConfirmation {
	UNKNOWN,
	CONFIRMED,
	NOT_CONFIRMED;

	public static DefectConfirmation fromBoolean(Boolean confirmed) {
		if (confirmed == null) {
			return UNKNOWN;
		}

		return confirmed ? CONFIRMED : NOT_CONFIRMED;
	}

	public Boolean toBoolean() {
		return switch (this) {
			case UNKNOWN -> null;
			case CONFIRMED -> true;
			case NOT_CONFIRMED -> false;
		};
	}

	public boolean isConfirmedOrUnknown() {
		return this != NOT_CONFIRMED;
	}
}