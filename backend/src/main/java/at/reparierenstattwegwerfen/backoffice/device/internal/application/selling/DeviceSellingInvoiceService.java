package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.accounting.AccountingApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingInvoiceUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceSold;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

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
		return deviceRepository.getById(deviceId).getInvoiceNumber();
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void assignInvoiceNumber(DeviceSold event) {
		Device device = deviceRepository.getById(event.getDeviceId());

		if (!device.hasInvoiceNumber()) {
			device.assignInvoiceNumber(accountingApi.requestNextInvoiceNumber());

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}