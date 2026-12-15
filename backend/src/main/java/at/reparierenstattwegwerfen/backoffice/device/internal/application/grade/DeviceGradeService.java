package at.reparierenstattwegwerfen.backoffice.device.internal.application.grade;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade.DeviceGradeSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade.DeviceGradeUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceGradeService implements DeviceGradeUseCase {

	private final DeviceGradeRepository deviceGradeRepository;
	private final DeviceRepository deviceRepository;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public List<DeviceGradeSummary> getAllGrades() {
		return deviceGradeRepository.findAll()
			.stream()
			.map(deviceGrade -> DeviceGradeSummary.builder().id(deviceGrade.getId()).name(deviceGrade.getName()).build())
			.toList();
	}

	@Transactional
	@Override
	public void updateGrade(Integer deviceId, Integer newGradeId, Actor actor) {
		Device device = deviceRepository.getById(deviceId);

		if (!device.hasGrade(newGradeId)) {
			DeviceGrade newGrade = deviceGradeRepository.getById(newGradeId);
			device.changeGrade(newGrade, actor);

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}