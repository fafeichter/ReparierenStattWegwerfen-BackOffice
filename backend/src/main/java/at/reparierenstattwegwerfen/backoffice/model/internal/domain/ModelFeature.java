package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class ModelFeature implements NamedId {

	private final Integer id;
	private final String name;
	private final ModelFeatureCategory modelFeatureCategory;

	public String getCategoryName() {
		return modelFeatureCategory.getValue();
	}
}