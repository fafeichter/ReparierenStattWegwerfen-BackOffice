package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingInvoiceUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Fabian Feichter
 * @since 28.10.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/selling/invoice")
@RequiredArgsConstructor
public class DeviceSellingInvoiceController {

	private final DeviceSellingInvoiceUseCase deviceSellingInvoiceUseCase;

	@GetMapping("/number")
	public Integer getDeviceSellingInvoiceNumber(@PathVariable Integer deviceId) {
		return deviceSellingInvoiceUseCase.getDeviceSellingInvoiceNumber(deviceId);
	}
}