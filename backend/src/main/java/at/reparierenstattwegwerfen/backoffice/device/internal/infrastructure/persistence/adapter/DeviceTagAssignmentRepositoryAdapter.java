package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagAssignment;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagAssignmentRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceTagAssignmentEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceTagAssignmentRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * @author Fabian Feichter
 * @since 11.10.2026
 */
@Repository
@RequiredArgsConstructor
public class DeviceTagAssignmentRepositoryAdapter implements DeviceTagAssignmentRepository {

	private final SpringDataDeviceTagAssignmentRepository jpaRepository;
	private final SpringDataDeviceRepository deviceJpaRepository;
	private final SpringDataDeviceTagRepository tagJpaRepository;

	@Override
	public void save(DeviceTagAssignment assignment) {
		var entity = new DeviceTagAssignmentEntity();
		entity.setId(assignment.getId());
		entity.setDevice(deviceJpaRepository.getReferenceById(assignment.getDeviceId().value()));
		entity.setDeviceTag(tagJpaRepository.getReferenceById(assignment.getTagId()));
		jpaRepository.save(entity);
	}

	@Override
	public void deleteByDeviceIdAndTagId(DeviceId deviceId, Integer tagId) {
		jpaRepository.deleteByDeviceIdAndDeviceTagId(deviceId.value(), tagId);
	}
}