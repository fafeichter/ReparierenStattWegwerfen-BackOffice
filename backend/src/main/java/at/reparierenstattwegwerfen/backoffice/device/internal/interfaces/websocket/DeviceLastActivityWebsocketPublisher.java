package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceLastActivityDto;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceLastActivityWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceActivityRepository deviceActivityRepository;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceActivityCreated event) {
		Integer deviceActivityId = event.getDeviceActivityId();
		DeviceActivity deviceActivity = deviceActivityRepository.getDeviceActivityById(deviceActivityId);

		DeviceLastActivityDto lastActivity = DeviceLastActivityDto.builder()
			.deviceId(deviceActivity.getDeviceId())
			.action(deviceActivity.getActivityType().getName())
			.actor(deviceActivity.getActor())
			.date(deviceActivity.getDate())
			.build();

		template.convertAndSend("/topic/devices/lastactivity", lastActivity);
	}
}