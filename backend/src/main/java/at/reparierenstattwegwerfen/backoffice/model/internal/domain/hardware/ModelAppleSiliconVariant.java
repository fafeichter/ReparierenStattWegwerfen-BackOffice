package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 14.11.2026
 */
@Getter
@Setter
public class ModelAppleSiliconVariant implements NamedId {

	private Integer id;
	private String name;
	private ModelAppleSiliconGeneration generation;
}