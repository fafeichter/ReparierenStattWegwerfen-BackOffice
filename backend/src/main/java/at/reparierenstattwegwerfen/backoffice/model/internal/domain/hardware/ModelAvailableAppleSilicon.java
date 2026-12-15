package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * An Apple Silicon chip as offered for one specific model, together with the storages and unified unifiedMemories sizes it can be
 * combined with.
 *
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class ModelAvailableAppleSilicon {

	private final Integer id;
	private final ModelAppleSilicon modelAppleSilicon;
	private final List<ModelStorage> availableStorages;
	private final List<ModelAppleSiliconUnifiedMemory> availableUnifiedMemories;
}