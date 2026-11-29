package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import lombok.Builder;
import lombok.Data;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Data
@Builder
public class Country {
	private final String name;
	private final String code;
}