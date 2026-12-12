package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Repository
@RequiredArgsConstructor
public class DeviceGradeRepositoryAdapter implements DeviceGradeRepository {

	private final SpringDataDeviceGradeRepository jpaRepository;
	private final DevicePersistenceMapper mapper;

	@Override
	public DeviceGrade getDeviceGradeById(Integer deviceGradeId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceGradeId));
	}

	@Override
	public List<DeviceGrade> getAllDeviceGrades() {
		return jpaRepository.getAllDeviceGrades()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}