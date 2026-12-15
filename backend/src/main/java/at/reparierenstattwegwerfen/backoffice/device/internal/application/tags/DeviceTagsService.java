package at.reparierenstattwegwerfen.backoffice.device.internal.application.tags;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.tags.DeviceTagsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.*;
import at.reparierenstattwegwerfen.backoffice.model.ModelDetailsService;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 11.10.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceTagsService implements DeviceTagsUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceTagRepository deviceTagRepository;
	private final DeviceAddedTagRepository deviceAddedTagRepository;
	private final ApplicationEventPublisher events;
	private final ModelDetailsService modelDetailsService;

	@Transactional
	@Override
	public void addTagToDevice(Integer deviceId, Integer newDeviceTagId, UserDetails actor) {
		DeviceAddedTag deviceAddedTag = new DeviceAddedTag();
		deviceAddedTag.setDevice(deviceRepository.getDeviceById(deviceId));
		deviceAddedTag.setDeviceTag(deviceTagRepository.getTagById(newDeviceTagId));
		deviceAddedTagRepository.saveDeviceTag(deviceAddedTag);

		DeviceTagAdded deviceTagAddedEvent = DeviceTagAdded.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.newDeviceTagId(newDeviceTagId)
			.build();
		events.publishEvent(deviceTagAddedEvent);
	}

	@Transactional
	@Override
	public void removeTagFromDevice(Integer deviceId, Integer oldDeviceTagId, UserDetails actor) {
		deviceAddedTagRepository.removeTagFromDevice(oldDeviceTagId);

		DeviceTagRemoved deviceTagRemovedEvent = DeviceTagRemoved.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.oldDeviceTagId(oldDeviceTagId)
			.build();
		events.publishEvent(deviceTagRemovedEvent);
	}

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getRemainingTagsForDevice(Integer deviceId) {
		Integer deviceModelId = deviceRepository.getDeviceById(deviceId).getModelId();
		Integer deviceModelSeriesId = modelDetailsService.getModelSeries(deviceModelId).getId();

		return deviceTagRepository.getRemainingTagsForDevice(deviceId, deviceModelSeriesId)
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}
}