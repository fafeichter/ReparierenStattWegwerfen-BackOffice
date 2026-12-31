package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.grade.DeviceGradeUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceGradeWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceGradeUseCase deviceGradeUseCase;
	private final NamedIdRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceGradeChanged event) {
		Integer deviceId = event.getDeviceId();
		NamedIdResponse grade = mapper.toResponse(deviceGradeUseCase.getGrade(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/grade", grade);
	}
}