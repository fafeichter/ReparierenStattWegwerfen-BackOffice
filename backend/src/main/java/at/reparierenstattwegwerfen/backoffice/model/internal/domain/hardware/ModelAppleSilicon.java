package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class ModelAppleSilicon implements NamedId {

	private final Integer id;
	private final String name;
	private final ModelAppleSiliconVariant variant;
	private final Integer numberCpuEfficiencyCores;
	private final Integer numberCpuPerformanceCores;
	private final Integer numberCpuSuperCores;
	private final Integer numberGpuCores;
}