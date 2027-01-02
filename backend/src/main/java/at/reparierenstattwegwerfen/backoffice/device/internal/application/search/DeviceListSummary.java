package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Value
public class DeviceListSummary<T> {
	BigDecimal totalCost;
	List<T> devices;
}