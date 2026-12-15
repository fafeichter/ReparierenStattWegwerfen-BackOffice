package at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Value
@Builder
public class ModelMatch {

	@NotNull
	NamedIdDto model;

	NamedIdDto modelColor;
	NamedIdDto modelStorage;
	NamedIdDto modelAppleSilicon;
	NamedIdDto modelAppleSiliconUnifiedMemory;

	Integer batteryMaximumCapacity;
	Integer batteryCycleCount;

	String serialNumber;

	@NotNull
	String reportedDefect;

	@NotNull
	String sellerFirstName;
	String sellerLastName;

	@NotNull
	Integer confidence;
}