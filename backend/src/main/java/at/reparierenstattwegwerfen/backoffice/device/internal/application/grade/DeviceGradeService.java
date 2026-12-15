package at.reparierenstattwegwerfen.backoffice.device.internal.application.grade;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade.DeviceGradeItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade.DeviceGradeUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceGradeService implements DeviceGradeUseCase {

	private final DeviceGradeRepository deviceGradeRepository;
	private final DeviceRepository deviceRepository;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public List<DeviceGradeItem> getAllGrades() {
		return deviceGradeRepository.getAllDeviceGrades()
			.stream()
			.map(deviceGrade -> DeviceGradeItem.builder().id(deviceGrade.getId()).name(deviceGrade.getName()).build())
			.toList();
	}

	@Transactional
	@Override
	public void updateGrade(Integer deviceId, Integer newGradeId, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);

		if (!Objects.equals(device.getGradeId(), newGradeId)) {
			device.setGrade(deviceGradeRepository.getDeviceGradeById(newGradeId));
			deviceRepository.saveDevice(device);

			DeviceGradeChanged deviceGradeChangedEvent = DeviceGradeChanged.builder()
				.source(this)
				.actor(actor)
				.deviceId(deviceId)
				.newGradeId(newGradeId)
				.build();
			events.publishEvent(deviceGradeChangedEvent);
		}
	}
}