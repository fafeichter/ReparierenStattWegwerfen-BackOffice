package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.accounting.AccountingApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceSold;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 28.10.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceSellingInvoiceService implements DeviceSellingInvoiceUseCase {

	private final DeviceRepository deviceRepository;
	private final AccountingApi accountingApi;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public Integer getDeviceSellingInvoiceNumber(Integer deviceId) {
		return deviceRepository.getById(DeviceId.of(deviceId)).getInvoiceNumber();
	}

	@ApplicationModuleListener
	public void assignInvoiceNumber(DeviceSold event) {
		Device device = deviceRepository.getById(DeviceId.of(event.getDeviceId()));

		if (!device.hasInvoiceNumber()) {
			device.assignInvoiceNumber(accountingApi.requestNextInvoiceNumber());

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}