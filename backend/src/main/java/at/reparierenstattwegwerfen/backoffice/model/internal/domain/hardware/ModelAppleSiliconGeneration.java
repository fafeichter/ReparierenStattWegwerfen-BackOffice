package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 14.11.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class ModelAppleSiliconGeneration implements NamedId {

	private final Integer id;
	private final String name;
}