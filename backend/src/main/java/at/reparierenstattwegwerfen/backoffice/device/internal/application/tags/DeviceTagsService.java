package at.reparierenstattwegwerfen.backoffice.device.internal.application.tags;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.*;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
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
	private final DeviceTagAssignmentRepository deviceTagAssignmentRepository;
	private final DomainEventPublisher eventPublisher;
	private final ModelApi modelApi;

	@Transactional
	@Override
	public void addTagToDevice(Integer deviceId, Integer newDeviceTagId, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		DeviceTag tag = deviceTagRepository.getById(newDeviceTagId);

		DeviceTagAssignment assignment = DeviceTagAssignment.assign(device.getDeviceId(), tag.getId(), actor);
		deviceTagAssignmentRepository.save(assignment);

		eventPublisher.publishEventsOf(assignment);
	}

	@Transactional
	@Override
	public void removeTagFromDevice(Integer deviceId, Integer oldDeviceTagId, Actor actor) {
		deviceTagAssignmentRepository.deleteByDeviceIdAndTagId(DeviceId.of(deviceId), oldDeviceTagId);

		eventPublisher.publish(DeviceTagRemoved.builder()
			.actor(actor)
			.deviceId(deviceId)
			.oldDeviceTagId(oldDeviceTagId)
			.build());
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getTag(Integer deviceTagId) {
		return NamedIdRef.from(deviceTagRepository.getById(deviceTagId));
	}

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getRemainingTagsForDevice(Integer deviceId) {
		ModelId deviceModelId = deviceRepository.getById(DeviceId.of(deviceId)).getModelId();
		Integer deviceModelSeriesId = modelApi.getModelSeries(deviceModelId).getId();

		return deviceTagRepository.findAllRemainingForDevice(DeviceId.of(deviceId), deviceModelSeriesId)
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}
}