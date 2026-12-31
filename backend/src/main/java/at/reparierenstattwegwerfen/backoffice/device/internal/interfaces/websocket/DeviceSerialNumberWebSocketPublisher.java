package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware.DeviceHardwareUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceSerialNumberChanged;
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
public class DeviceSerialNumberWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceHardwareUseCase deviceHardwareUseCase;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSerialNumberChanged event) {
		Integer deviceId = event.getDeviceId();
		String serialNumber = deviceHardwareUseCase.getSerialNumber(deviceId);

		template.convertAndSend("/topic/devices/" + deviceId + "/serial-number", Optional.ofNullable(serialNumber));
	}
}