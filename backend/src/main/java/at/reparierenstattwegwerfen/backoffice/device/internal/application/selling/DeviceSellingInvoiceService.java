package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.accounting.AccountingInvoiceService;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingInvoiceUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceSold;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.SystemUser;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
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
	private final AccountingInvoiceService accountingInvoiceService;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public Integer getDeviceSellingInvoiceNumber(Integer deviceId) {
		return deviceRepository.getDeviceById(deviceId).getInvoiceNumber();
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void setDeviceInvoiceNumber(DeviceSold event) {
		Integer deviceId = event.getDeviceId();
		Device device = deviceRepository.getDeviceById(deviceId);

		if (!device.hasInvoiceNumber()) {
			Integer nextInvoiceNumber = accountingInvoiceService.requestNextInvoiceNumber();
			device.setInvoiceNumber(nextInvoiceNumber);

			deviceRepository.saveDevice(device);

			DeviceSellingInvoiceNumberAssigned deviceSellingInvoiceNumberAssignedEvent =
				DeviceSellingInvoiceNumberAssigned.builder()
					.source(this)
					.actor(SystemUser.get())
					.deviceId(deviceId)
					.invoiceNumber(nextInvoiceNumber)
					.build();
			events.publishEvent(deviceSellingInvoiceNumberAssignedEvent);
		}
	}
}