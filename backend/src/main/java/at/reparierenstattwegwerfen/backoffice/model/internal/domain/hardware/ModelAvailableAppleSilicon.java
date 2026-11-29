package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * An Apple Silicon chip as offered for one specific model, together with the storages and unified unifiedMemories sizes it can be
 * combined with.
 *
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Getter
@Setter
public class ModelAvailableAppleSilicon {

	private Integer id;
	private ModelAppleSilicon modelAppleSilicon;
	private List<ModelStorage> availableStorages;
	private List<ModelAppleSiliconUnifiedMemory> availableUnifiedMemories;
}