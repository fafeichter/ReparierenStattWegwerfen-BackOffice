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
public class ModelAppleSiliconUnifiedMemory implements NamedId {

	private final Integer id;
	private final Short size;
	private final DataUnit unit;

	@Override
	public String getName() {
		return DataUnit.describe(size, unit);
	}
}