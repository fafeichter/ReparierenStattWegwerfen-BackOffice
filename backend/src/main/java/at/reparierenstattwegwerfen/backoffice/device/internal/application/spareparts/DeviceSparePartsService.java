package at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts.AddDeviceSparePartCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts.DeviceSparePartItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts.DeviceSparePartsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.model.ModelDetailsService;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.sparepart.SparePartService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
	private final SparePartService sparePartService;
	private final DeviceRepository deviceRepository;
	private final ModelDetailsService modelDetailsService;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public List<DeviceSparePartItem> load(Integer deviceId) {
		return deviceInstalledSparePartRepository.getInstalledSparePartsForDevice(deviceId)
			.stream()
			.map(deviceSparePart -> {
				NamedIdRef sparePart = sparePartService.getSparePartById(deviceSparePart.getSparePartId());
				return DeviceSparePartItem.builder()
					.deviceSparePartId(deviceSparePart.getId())
					.name(sparePart.getName())
					.priceNetto(deviceSparePart.getPriceNetto())
					.date(deviceSparePart.getDate())
					.build();
			}).toList();
	}

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getAvailableSparePartsForDevice(@NonNull Integer deviceId) {
		Set<Integer> alreadyAddedSparePartsIds = deviceInstalledSparePartRepository
			.getInstalledSparePartsForDevice(deviceId)
			.stream()
			.map(DeviceInstalledSparePart::getSparePartId)
			.collect(toUnmodifiableSet());

		Integer modelId = deviceRepository.getDeviceById(deviceId).getModelId();
		Integer modelSeriesId = modelDetailsService.getModelSeries(modelId).getId();

		return sparePartService.getSparePartsForModelSeriesExcluding(
			modelSeriesId,
			alreadyAddedSparePartsIds);
	}

	@Transactional
	@Override
	public void addDeviceSparePart(Integer deviceId, AddDeviceSparePartCommand newDeviceSparePartDto, UserDetails actor) {
		DeviceInstalledSparePart deviceInstalledSparePart = new DeviceInstalledSparePart();
		deviceInstalledSparePart.setDeviceId(deviceId);
		deviceInstalledSparePart.setSparePartId(newDeviceSparePartDto.getSparePartId());
		deviceInstalledSparePart.setPriceNetto(newDeviceSparePartDto.getPriceNetto());
		deviceInstalledSparePart.setDate(LocalDateTime.now());

		Integer newDeviceSparePartsId = deviceInstalledSparePartRepository.saveInstalledSparePart(deviceInstalledSparePart).getId();

		DeviceSparePartAdded deviceSparePartAddedEvent = DeviceSparePartAdded.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.deviceSparePartId(newDeviceSparePartsId)
			.build();
		events.publishEvent(deviceSparePartAddedEvent);
	}

	@Transactional
	@Override
	public void deleteDeviceSparePart(Integer deviceId, Integer oldDeviceSparePartId, UserDetails actor) {
		DeviceInstalledSparePart deviceSparePart = deviceInstalledSparePartRepository.getInstalledSparePartById(oldDeviceSparePartId);
		String oldSparePartName = sparePartService.getSparePartById(deviceSparePart.getSparePartId()).getName();
		Double oldSparePartPriceNetto = deviceSparePart.getPriceNetto();

		DeviceSparePartDeleted deviceSparePartDeletedEvent = DeviceSparePartDeleted.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.oldDeviceSparePartId(oldDeviceSparePartId)
			.oldDeviceSparePartName(oldSparePartName)
			.oldDeviceSparePartPriceNetto(oldSparePartPriceNetto)
			.build();
		events.publishEvent(deviceSparePartDeletedEvent);

		deviceInstalledSparePartRepository.deleteInstalledSparePartById(oldDeviceSparePartId);
	}
}