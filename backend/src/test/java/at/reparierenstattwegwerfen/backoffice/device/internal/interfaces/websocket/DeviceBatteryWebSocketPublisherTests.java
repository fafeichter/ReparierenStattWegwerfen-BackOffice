package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryHealthDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryHealthUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBatteryHealthResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
class DeviceBatteryWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceBatteryHealthUseCase batteryHealthUseCase = mock(DeviceBatteryHealthUseCase.class);
	private final DeviceBatteryStatusUseCase batteryStatusUseCase = mock(DeviceBatteryStatusUseCase.class);
	private final DeviceDetailsRestMapper mapper = mock(DeviceDetailsRestMapper.class);
	private final NamedIdRestMapper namedIdMapper = mock(NamedIdRestMapper.class);
	private final DeviceBatteryWebSocketPublisher publisher =
		new DeviceBatteryWebSocketPublisher(template, batteryHealthUseCase, batteryStatusUseCase, mapper, namedIdMapper);

	@Test
	void pushesTheChangedBatteryHealthToItsTopicOfTheDevice() {
		DeviceBatteryHealthDetails details = DeviceBatteryHealthDetails.builder()
			.maximumCapacity(88).cycleCount(150)
			.build();
		DeviceBatteryHealthResponse response = DeviceBatteryHealthResponse.builder()
			.maximumCapacity(88).cycleCount(150)
			.build();
		when(batteryHealthUseCase.getBatteryHealth(7)).thenReturn(details);
		when(mapper.toResponse(details)).thenReturn(response);

		publisher.on(DeviceBatteryHealthChanged.builder().actor(ACTOR).deviceId(7).maximumCapacity(88).cycleCount(150).build());

		verify(template).convertAndSend("/topic/devices/7/battery-health", (Object) response);
	}

	@Test
	void pushesTheChangedBatteryStatusToItsTopicOfTheDevice() {
		NamedIdRef batteryStatus = new NamedIdRef(3, "Not replaced");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("Not replaced").build();
		when(batteryStatusUseCase.getBatteryStatus(7)).thenReturn(batteryStatus);
		when(namedIdMapper.toResponse(batteryStatus)).thenReturn(response);

		publisher.on(DeviceBatteryStatusChanged.builder().actor(ACTOR).deviceId(7).newBatteryStatusId(3).build());

		verify(template).convertAndSend("/topic/devices/7/battery-status", (Object) Optional.of(response));
	}

	@Test
	void pushesAnEmptyValueWhenTheBatteryStatusIsNotSetAnymore() {
		when(batteryStatusUseCase.getBatteryStatus(7)).thenReturn(null);

		publisher.on(DeviceBatteryStatusChanged.builder().actor(ACTOR).deviceId(7).build());

		verify(template).convertAndSend("/topic/devices/7/battery-status", (Object) Optional.empty());
	}
}