package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Data
@Builder
public class DeviceBaseDetailsResponse {

	@NotNull
	private final Integer deviceId;

	@NotNull
	private final NamedIdResponse status;

	@NotNull
	private final NamedIdResponse model;

	@NotNull
	private final String modelNumber;

	@NotNull
	private final NamedIdResponse grade;

	@NotNull
	private final String technicalSpecsUrl;

	@Valid
	private final NamedIdResponse appleSilicon;

	@Valid
	private final NamedIdResponse unifiedMemory;

	@Valid
	private final NamedIdResponse storage;

	@Valid
	private final NamedIdResponse color;
	private final String serialNumber;
	private final Integer batteryMaximumCapacity;
	private final Integer batteryCycleCount;

	@Valid
	private final NamedIdResponse batteryStatus;

	@Valid
	private final List<NamedIdResponse> tags;
}