package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Repository
@RequiredArgsConstructor
public class DeviceRepositoryAdapter implements DeviceRepository {

	private final SpringDataDeviceRepository jpaRepository;
	private final DevicePersistenceMapper mapper;

	@Override
	public Device getDeviceById(Integer deviceId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceId));
	}

	@Override
	public Device saveDevice(Device device) {
		var entity = mapper.toEntity(device);
		var saved = jpaRepository.save(entity);
		return mapper.toDomain(saved);
	}


	@Override
	public List<Device> getDeviceBySellerBusinessPartnerId(Integer sellerBusinessPartnerId) {
		return jpaRepository.getDeviceBySellerBusinessPartnerId(sellerBusinessPartnerId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> getDevicesOrdered() {
		return jpaRepository.getDevicesOrdered()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> getDevicesToFinish() {
		return jpaRepository.getDevicesToFinish()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> getDevicesOfferedForSale() {
		return jpaRepository.getDevicesOfferedForSale()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> getByBuyerBusinessPartnerId(Integer buyerBusinessPartnerId) {
		return jpaRepository.getByBuyerBusinessPartnerId(buyerBusinessPartnerId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public void archiveSoldDevices(List<Integer> deviceIds) {
		jpaRepository.archiveSoldDevices(deviceIds);
	}

	@Override
	public List<Integer> findDevicesToArchive() {
		return jpaRepository.findDevicesToArchive();
	}

	@Override
	public Page<Device> search(Pageable page, Boolean includeInactiveDevices) {
		return jpaRepository.search(page, includeInactiveDevices)
			.map(mapper::toDomain);
	}

	@Override
	public List<Integer> findDeviceIdsBySerialNumber(String serialNumber) {
		return jpaRepository.findDeviceIdsBySerialNumber(serialNumber);
	}

	@Override
	public List<Integer> findDeviceIdsByUrl(String deviceUrl) {
		return jpaRepository.findDeviceIdsByUrl(deviceUrl);
	}
}