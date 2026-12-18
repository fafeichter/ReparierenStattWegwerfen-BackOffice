package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.SOLD;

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
	public Device getById(DeviceId deviceId) {
		return mapper.toDomain(jpaRepository.findById(deviceId.value())
			.orElseThrow(() -> new EntityNotFoundException("Device " + deviceId + " not found")));
	}

	@Override
	public Device save(Device device) {
		var entity = mapper.toEntity(device);
		var saved = jpaRepository.save(entity);
		return mapper.toDomain(saved);
	}

	@Override
	public List<Device> findAllBySeller(BusinessPartnerId sellerBusinessPartnerId) {
		return jpaRepository.findAllBySellerBusinessPartnerId(sellerBusinessPartnerId.value())
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Device> findAllByBuyer(BusinessPartnerId buyerBusinessPartnerId) {
		return jpaRepository.findAllByBuyerBusinessPartnerId(buyerBusinessPartnerId.value())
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
	public List<DeviceId> findIdsToArchive(LocalDate soldBefore) {
		return jpaRepository.findIdsWithStatusSoldBefore(SOLD, soldBefore)
			.stream()
			.map(DeviceId::of)
			.toList();
	}

	@Override
	public PageResult<Device> search(PageQuery query, Boolean includeInactiveDevices) {
		var page = jpaRepository.search(PageMapper.toPageable(query), includeInactiveDevices)
			.map(mapper::toDomain);
		return PageMapper.toResult(page, query);
	}

	@Override
    public List<DeviceId> findIdsBySerialNumber(String serialNumber) {
        return jpaRepository.findDeviceIdsBySerialNumber(serialNumber).stream().map(DeviceId::of).toList();
	}

	@Override
    public List<DeviceId> findIdsByUrl(String deviceUrl) {
        return jpaRepository.findDeviceIdsByUrl(deviceUrl).stream().map(DeviceId::of).toList();
	}
}