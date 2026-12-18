package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Value
@Builder
public class ModelMatchResponse {

	@NotNull
	NamedIdResponse model;

	NamedIdResponse modelColor;
	NamedIdResponse modelStorage;
	NamedIdResponse modelAppleSilicon;
	NamedIdResponse modelAppleSiliconUnifiedMemory;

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