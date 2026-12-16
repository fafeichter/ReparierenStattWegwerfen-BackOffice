package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class DisplayValue {

	static String orDash(String value) {
		return (value != null && !value.isBlank()) ? value.trim() : "-";
	}
}