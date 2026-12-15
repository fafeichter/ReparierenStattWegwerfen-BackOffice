package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
final class DisplayValue {

	private DisplayValue() {
	}

	static String orDash(String value) {
		return (value != null && !value.isBlank()) ? value.trim() : "-";
	}
}