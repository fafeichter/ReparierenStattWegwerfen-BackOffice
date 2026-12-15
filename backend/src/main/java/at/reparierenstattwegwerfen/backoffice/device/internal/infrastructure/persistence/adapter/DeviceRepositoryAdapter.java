package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import lombok.RequiredArgsConstructor;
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
	public Device getById(Integer deviceId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceId));
	}

	@Override
	public Device save(Device device) {
		var entity = mapper.toEntity(device);
		var saved = jpaRepository.save(entity);
		return mapper.toDomain(saved);
	}

	@Override
	public List<Device> findAllBySeller(Integer sellerBusinessPartnerId) {
		return jpaRepository.getDeviceBySellerBusinessPartnerId(sellerBusinessPartnerId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> findAllByBuyer(Integer buyerBusinessPartnerId) {
		return jpaRepository.getByBuyerBusinessPartnerId(buyerBusinessPartnerId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> findAllOrdered() {
		return jpaRepository.getDevicesOrdered()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> findAllToFinish() {
		return jpaRepository.getDevicesToFinish()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> findAllOfferedForSale() {
		return jpaRepository.getDevicesOfferedForSale()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> findAllToArchive() {
		return jpaRepository.findDevicesToArchive()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public PageResult<Device> search(PageQuery query, Boolean includeInactiveDevices) {
		var page = jpaRepository.search(PageMapper.toPageable(query), includeInactiveDevices)
			.map(mapper::toDomain);
		return PageMapper.toResult(page, query);
	}

	@Override
	public List<Integer> findIdsBySerialNumber(String serialNumber) {
		return jpaRepository.findDeviceIdsBySerialNumber(serialNumber);
	}

	@Override
	public List<Integer> findIdsByUrl(String deviceUrl) {
		return jpaRepository.findDeviceIdsByUrl(deviceUrl);
	}
}