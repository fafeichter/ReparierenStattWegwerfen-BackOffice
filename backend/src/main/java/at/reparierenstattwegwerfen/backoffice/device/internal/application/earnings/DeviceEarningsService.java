package at.reparierenstattwegwerfen.backoffice.device.internal.application.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings.DeviceEarning;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 31.10.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceEarningsService implements DeviceEarningsUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceInstalledSparePartRepository deviceInstalledSparePartRepository;

	@Transactional(readOnly = true)
	@Override
	public BigDecimal getDeviceEarnings(Integer deviceId) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		List<DeviceInstalledSparePart> spareParts = deviceInstalledSparePartRepository.findAllByDeviceId(device.getDeviceId());

		return Money.amountOrNull(new DeviceEarning(device, spareParts).getEarning());
	}
}