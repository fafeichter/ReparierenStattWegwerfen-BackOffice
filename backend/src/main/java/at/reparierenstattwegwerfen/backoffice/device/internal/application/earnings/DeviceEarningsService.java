package at.reparierenstattwegwerfen.backoffice.device.internal.application.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.earnings.DeviceEarningsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings.DeviceEarning;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
	public Double getDeviceEarnings(Integer deviceId) {
		Device device = deviceRepository.getDeviceById(deviceId);
		List<DeviceInstalledSparePart> spareParts = deviceInstalledSparePartRepository.getInstalledSparePartsForDevice(deviceId);

		return new DeviceEarning(device, spareParts).getEarning();
	}
}