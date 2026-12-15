package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.creation;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class CreateNewDeviceCommand {
	BusinessPartnerPlaceholder businessPartnerPlaceholder;
	String url;
	Integer modelId;
	Integer modelColorId;
	Integer modelAppleSiliconId;
	Integer modelAppleSiliconUnifiedMemoryId;
	Integer modelStorageId;
	String serialNumber;
	Double purchasePrice;
	LocalDate buyingDate;
	String defect;
	Integer batteryMaximumCapacity;
	Integer batteryCycleCount;

	@Value
	@Builder
	public static class BusinessPartnerPlaceholder {
		String firstName;
		String lastName;
	}
}