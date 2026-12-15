package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSellingInvoiceUseCase {

	Integer getDeviceSellingInvoiceNumber(Integer deviceId);
}