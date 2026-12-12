package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNote;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DeviceNotePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Repository
@RequiredArgsConstructor
public class DeviceNoteRepositoryAdapter implements DeviceNoteRepository {

	private final SpringDataDeviceNoteRepository jpaRepository;
	private final DeviceNotePersistenceMapper mapper;

	@Override
	public DeviceNote getDeviceNoteById(Integer deviceNoteId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceNoteId));
	}

	@Override
	public DeviceNote saveDeviceNote(DeviceNote deviceNote) {
		var entity = mapper.toEntity(deviceNote);
		var saved = jpaRepository.save(entity);
		return mapper.toDomain(saved);
	}

	@Override
	public void deleteDeviceNoteById(Integer deviceNoteId) {
		jpaRepository.deleteById(deviceNoteId);
	}

	@Override
	public List<DeviceNote> getDeviceNotesForDevice(Integer deviceId) {
		return jpaRepository.getDeviceNotesForDevice(deviceId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}