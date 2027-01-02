package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Value
@Builder
public class DevicesOfferedForSaleResponse {

	@NotNull
	BigDecimal totalCost;

	@NotNull
	List<DeviceOfferedForSaleResponse> devices;
}