package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceBaseView {
	Integer deviceId;
	NamedIdRef status;
	NamedIdRef model;
	String modelNumber;
	NamedIdRef grade;
	String technicalSpecsUrl;
	NamedIdRef appleSilicon;
	NamedIdRef unifiedMemory;
	NamedIdRef storage;
	NamedIdRef color;
	String serialNumber;
	Integer batteryMaximumCapacity;
	Integer batteryCycleCount;
	NamedIdRef batteryStatus;
	List<NamedIdRef> tags;
}