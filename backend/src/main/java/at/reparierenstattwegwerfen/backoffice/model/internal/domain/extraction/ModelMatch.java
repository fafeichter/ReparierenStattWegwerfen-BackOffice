package at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Value
@Builder
public class ModelMatch {

	NamedIdRef model;

	NamedIdRef modelColor;
	NamedIdRef modelStorage;
	NamedIdRef modelAppleSilicon;
	NamedIdRef modelAppleSiliconUnifiedMemory;

	Integer batteryMaximumCapacity;
	Integer batteryCycleCount;

	String serialNumber;

	String reportedDefect;

	String sellerFirstName;
	String sellerLastName;

	Integer confidence;
}