package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@Data
@Builder
public class DeviceBusinessPartnersResponse {

	private List<NamedIdResponse> soldDevices;
	private List<NamedIdResponse> boughtDevices;
}