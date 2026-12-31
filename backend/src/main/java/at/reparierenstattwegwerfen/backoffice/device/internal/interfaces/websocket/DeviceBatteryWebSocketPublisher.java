package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryHealthUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBatteryHealthResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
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
@RegisterReflectionForBinding(DeviceBatteryHealthResponse.class)
public class DeviceBatteryWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceBatteryHealthUseCase deviceBatteryHealthUseCase;
	private final DeviceBatteryStatusUseCase deviceBatteryStatusUseCase;
	private final DeviceDetailsRestMapper mapper;
	private final NamedIdRestMapper namedIdMapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceBatteryHealthChanged event) {
		Integer deviceId = event.getDeviceId();
		DeviceBatteryHealthResponse batteryHealth = mapper.toResponse(deviceBatteryHealthUseCase.getBatteryHealth(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/battery-health", batteryHealth);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceBatteryStatusChanged event) {
		Integer deviceId = event.getDeviceId();
		NamedIdResponse batteryStatus = namedIdMapper.toResponse(deviceBatteryStatusUseCase.getBatteryStatus(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/battery-status", Optional.ofNullable(batteryStatus));
	}
}