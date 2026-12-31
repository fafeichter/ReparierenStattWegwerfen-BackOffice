package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware.DeviceHardwareUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceAppleSiliconChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceColorChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceStorageChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceUnifiedMemoryChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceHardwareWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceHardwareUseCase deviceHardwareUseCase;
	private final NamedIdRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceAppleSiliconChanged event) {
		Integer deviceId = event.getDeviceId();
		NamedIdResponse appleSilicon = mapper.toResponse(deviceHardwareUseCase.getAppleSilicon(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/apple-silicon", Optional.ofNullable(appleSilicon));
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceUnifiedMemoryChanged event) {
		Integer deviceId = event.getDeviceId();
		NamedIdResponse unifiedMemory = mapper.toResponse(deviceHardwareUseCase.getUnifiedMemory(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/unified-memory", Optional.ofNullable(unifiedMemory));
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceStorageChanged event) {
		Integer deviceId = event.getDeviceId();
		NamedIdResponse storage = mapper.toResponse(deviceHardwareUseCase.getStorage(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/storage", Optional.ofNullable(storage));
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceColorChanged event) {
		Integer deviceId = event.getDeviceId();
		NamedIdResponse color = mapper.toResponse(deviceHardwareUseCase.getColor(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/color", Optional.ofNullable(color));
	}
}