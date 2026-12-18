package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DeviceInstalledSparePartPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Repository
@RequiredArgsConstructor
public class DeviceInstalledSparePartRepositoryAdapter implements DeviceInstalledSparePartRepository {

	private final SpringDataDeviceInstalledSparePartRepository jpaRepository;
	private final DeviceInstalledSparePartPersistenceMapper mapper;

	@Override
	public DeviceInstalledSparePart getById(Integer installedSparePartId) {
		return mapper.toDomain(jpaRepository.getReferenceById(installedSparePartId));
	}

	@Override
	public DeviceInstalledSparePart save(DeviceInstalledSparePart sparePart) {
		var entity = mapper.toEntity(sparePart);
		var saved = jpaRepository.save(entity);
		return mapper.toDomain(saved);
	}

	@Override
	public void deleteById(Integer installedSparePartId) {
		jpaRepository.deleteById(installedSparePartId);
	}

	@Override
	public List<DeviceInstalledSparePart> findAllByDeviceId(DeviceId deviceId) {
		return jpaRepository.getSparePartsForDevice(deviceId.value())
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public Map<DeviceId, List<DeviceInstalledSparePart>> findAllByDeviceIds(Collection<DeviceId> deviceIds) {
		Map<DeviceId, List<DeviceInstalledSparePart>> sparePartsByDevice = new HashMap<>();

		if (deviceIds.isEmpty()) {
			return sparePartsByDevice;
		}

		jpaRepository.getSparePartsForDevices(deviceIds.stream().map(DeviceId::value).toList())
			.stream()
			.map(mapper::toDomain)
			.forEach(sparePart -> sparePartsByDevice
				.computeIfAbsent(sparePart.getDeviceId(), key -> new ArrayList<>())
				.add(sparePart));

		return sparePartsByDevice;
	}
}