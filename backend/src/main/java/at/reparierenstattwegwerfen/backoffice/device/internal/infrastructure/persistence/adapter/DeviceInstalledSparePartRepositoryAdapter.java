package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DeviceInstalledSparePartPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceInstalledSparePartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
	public List<DeviceInstalledSparePart> findAllByDeviceId(Integer deviceId) {
		return jpaRepository.getSparePartsForDevice(deviceId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public Map<Integer, List<DeviceInstalledSparePart>> findAllByDeviceIds(Collection<Integer> deviceIds) {
		Map<Integer, List<DeviceInstalledSparePart>> sparePartsByDevice = new HashMap<>();
		if (deviceIds.isEmpty()) {
			return sparePartsByDevice;
		}
		jpaRepository.getSparePartsForDevices(deviceIds)
			.stream()
			.map(mapper::toDomain)
			.forEach(sparePart -> sparePartsByDevice
				.computeIfAbsent(sparePart.getDeviceId(), key -> new ArrayList<>())
				.add(sparePart));
		return sparePartsByDevice;
	}
}