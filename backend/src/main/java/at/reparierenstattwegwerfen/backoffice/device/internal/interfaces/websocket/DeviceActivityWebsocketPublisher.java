package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceActivityDto;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceActivityWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceActivityRepository deviceActivityRepository;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceActivityCreated event) {
		DeviceActivity deviceActivity = deviceActivityRepository.getDeviceActivityById(event.getDeviceActivityId());

		DeviceActivityDto deviceActivityDto = DeviceActivityDto.builder()
			.deviceActivityId(deviceActivity.getId())
			.action(deviceActivity.getActivityType().getName())
			.value(deviceActivity.getName())
			.actor(deviceActivity.getActor())
			.date(deviceActivity.getDate())
			.build();

		template.convertAndSend("/topic/devices/" + deviceActivity.getDeviceId() + "/activities", deviceActivityDto);
	}
}