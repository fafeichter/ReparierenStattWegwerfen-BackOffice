package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.model;

import lombok.Builder;
import lombok.Data;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Data
@Builder
public class CountryReferenceData {
	private final String name;
	private final String code;
}