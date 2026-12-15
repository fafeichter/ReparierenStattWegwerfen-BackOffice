package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class ModelFeatureCategory {

	private final Integer id;
	private final String value;
}