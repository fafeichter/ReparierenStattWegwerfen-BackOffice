package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceBusinessPartners {
	List<NamedIdRef> soldDevices;
	List<NamedIdRef> boughtDevices;
}