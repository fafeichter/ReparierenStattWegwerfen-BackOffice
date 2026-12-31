package at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import at.reparierenstattwegwerfen.backoffice.sparepart.SparePartApi;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.toUnmodifiableSet;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceSparePartsService implements DeviceSparePartsUseCase {

	private final DeviceInstalledSparePartRepository deviceInstalledSparePartRepository;
	private final SparePartApi sparePartApi;
	private final DeviceRepository deviceRepository;
	private final ModelApi modelApi;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public List<DeviceSparePartSummary> load(Integer deviceId) {
		return deviceInstalledSparePartRepository.findAllByDeviceId(DeviceId.of(deviceId))
			.stream()
			.map(this::toSummary)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceSparePartSummary getDeviceSparePart(Integer deviceSparePartId) {
		return toSummary(deviceInstalledSparePartRepository.getById(deviceSparePartId));
	}

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getAvailableSparePartsForDevice(@NonNull Integer deviceId) {
		Set<Integer> alreadyAddedSparePartsIds = deviceInstalledSparePartRepository
			.findAllByDeviceId(DeviceId.of(deviceId))
			.stream()
			.map(DeviceInstalledSparePart::getSparePartId)
			.collect(toUnmodifiableSet());

		ModelId modelId = deviceRepository.getById(DeviceId.of(deviceId)).getModelId();
		Integer modelSeriesId = modelApi.getModelSeries(modelId).getId();

		return sparePartApi.getSparePartsForModelSeriesExcluding(modelSeriesId, alreadyAddedSparePartsIds);
	}

	@Transactional
	@Override
	public void addDeviceSparePart(Integer deviceId, AddDeviceSparePartCommand command, Actor actor) {
		DeviceInstalledSparePart sparePart = DeviceInstalledSparePart.install(DeviceId.of(deviceId), command.getSparePartId(),
			Money.of(command.getPriceNetto()), actor);

		Integer newDeviceSparePartId = deviceInstalledSparePartRepository.save(sparePart).getId();

		eventPublisher.publishEventsOf(sparePart, newDeviceSparePartId);
	}

	@Transactional
	@Override
	public void deleteDeviceSparePart(Integer deviceId, Integer oldDeviceSparePartId, Actor actor) {
		DeviceInstalledSparePart sparePart = deviceInstalledSparePartRepository.getById(oldDeviceSparePartId);
		String oldSparePartName = sparePartApi.getSparePartById(sparePart.getSparePartId()).getName();

		sparePart.remove(oldSparePartName, actor);
		eventPublisher.publishEventsOf(sparePart);

		deviceInstalledSparePartRepository.deleteById(oldDeviceSparePartId);
	}

	private DeviceSparePartSummary toSummary(DeviceInstalledSparePart deviceSparePart) {
		NamedIdRef sparePart = sparePartApi.getSparePartById(deviceSparePart.getSparePartId());

		return DeviceSparePartSummary.builder()
			.deviceSparePartId(deviceSparePart.getId())
			.name(sparePart.getName())
			.priceNetto(Money.amountOrNull(deviceSparePart.getPriceNet()))
			.date(deviceSparePart.getDate())
			.build();
	}
}