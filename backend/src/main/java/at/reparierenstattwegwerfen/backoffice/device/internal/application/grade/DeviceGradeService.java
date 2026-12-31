package at.reparierenstattwegwerfen.backoffice.device.internal.application.grade;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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
			.map(deviceGrade -> DeviceGradeSummary.builder()
				.id(deviceGrade.getId())
				.name(deviceGrade.getName())
				.build())
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getGrade(Integer deviceId) {
		return Optional.ofNullable(deviceRepository.getGradeId(DeviceId.of(deviceId)))
			.map(deviceGradeRepository::getById)
			.map(NamedIdRef::from)
			.orElse(null);
	}

	@Transactional
	@Override
	public void updateGrade(Integer deviceId, Integer newGradeId, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));

		if (!device.hasGrade(newGradeId)) {
			DeviceGrade newGrade = deviceGradeRepository.getById(newGradeId);
			device.changeGrade(newGrade, actor);

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}