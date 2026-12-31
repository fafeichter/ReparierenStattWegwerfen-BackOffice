package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware.DeviceHardwareUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceSerialNumberChanged;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
class DeviceSerialNumberWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceHardwareUseCase hardwareUseCase = mock(DeviceHardwareUseCase.class);
	private final DeviceSerialNumberWebSocketPublisher publisher =
		new DeviceSerialNumberWebSocketPublisher(template, hardwareUseCase);

	@Test
	void pushesTheChangedSerialNumberToItsTopicOfTheDevice() {
		when(hardwareUseCase.getSerialNumber(7)).thenReturn("C02ABCDE1234");

		publisher.on(DeviceSerialNumberChanged.builder().actor(ACTOR).deviceId(7).serialNumber("C02ABCDE1234").build());

		verify(template).convertAndSend("/topic/devices/7/serial-number", (Object) Optional.of("C02ABCDE1234"));
	}

	@Test
	void pushesAnEmptyValueWhenTheSerialNumberIsNotSetAnymore() {
		when(hardwareUseCase.getSerialNumber(7)).thenReturn(null);

		publisher.on(DeviceSerialNumberChanged.builder().actor(ACTOR).deviceId(7).build());

		verify(template).convertAndSend("/topic/devices/7/serial-number", (Object) Optional.empty());
	}
}