package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware.DeviceHardwareUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceAppleSiliconChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceColorChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceStorageChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceUnifiedMemoryChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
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
class DeviceHardwareWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceHardwareUseCase hardwareUseCase = mock(DeviceHardwareUseCase.class);
	private final NamedIdRestMapper mapper = mock(NamedIdRestMapper.class);
	private final DeviceHardwareWebSocketPublisher publisher =
		new DeviceHardwareWebSocketPublisher(template, hardwareUseCase, mapper);

	@Test
	void pushesTheChangedAppleSiliconToItsTopicOfTheDevice() {
		NamedIdRef appleSilicon = new NamedIdRef(3, "M3");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("M3").build();
		when(hardwareUseCase.getAppleSilicon(7)).thenReturn(appleSilicon);
		when(mapper.toResponse(appleSilicon)).thenReturn(response);

		publisher.on(DeviceAppleSiliconChanged.builder().actor(ACTOR).deviceId(7).modelAppleSiliconId(3).build());

		verify(template).convertAndSend("/topic/devices/7/apple-silicon", (Object) Optional.of(response));
	}

	@Test
	void pushesTheChangedUnifiedMemoryToItsTopicOfTheDevice() {
		NamedIdRef unifiedMemory = new NamedIdRef(3, "16 GB");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("16 GB").build();
		when(hardwareUseCase.getUnifiedMemory(7)).thenReturn(unifiedMemory);
		when(mapper.toResponse(unifiedMemory)).thenReturn(response);

		publisher.on(DeviceUnifiedMemoryChanged.builder().actor(ACTOR).deviceId(7).modelUnifiedMemoryId(3).build());

		verify(template).convertAndSend("/topic/devices/7/unified-memory", (Object) Optional.of(response));
	}

	@Test
	void pushesTheChangedStorageToItsTopicOfTheDevice() {
		NamedIdRef storage = new NamedIdRef(3, "512 GB");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("512 GB").build();
		when(hardwareUseCase.getStorage(7)).thenReturn(storage);
		when(mapper.toResponse(storage)).thenReturn(response);

		publisher.on(DeviceStorageChanged.builder().actor(ACTOR).deviceId(7).modelStorageId(3).build());

		verify(template).convertAndSend("/topic/devices/7/storage", (Object) Optional.of(response));
	}

	@Test
	void pushesTheChangedColorToItsTopicOfTheDevice() {
		NamedIdRef color = new NamedIdRef(3, "Silver");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("Silver").build();
		when(hardwareUseCase.getColor(7)).thenReturn(color);
		when(mapper.toResponse(color)).thenReturn(response);

		publisher.on(DeviceColorChanged.builder().actor(ACTOR).deviceId(7).modelColorId(3).build());

		verify(template).convertAndSend("/topic/devices/7/color", (Object) Optional.of(response));
	}

	@Test
	void pushesAnEmptyValueWhenTheColorIsNotSetAnymore() {
		when(hardwareUseCase.getColor(7)).thenReturn(null);

		publisher.on(DeviceColorChanged.builder().actor(ACTOR).deviceId(7).build());

		verify(template).convertAndSend("/topic/devices/7/color", (Object) Optional.empty());
	}
}