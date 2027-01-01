package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.defects.DeviceDefectDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceDefectsDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Component
@RequiredArgsConstructor
public class DeviceDefectsWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceDefectDetailsUseCase deviceDefectDetailsUseCase;
	private final DeviceDetailsRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceReportedDefectChanged event) {
		sendDefects(event.getDeviceId());
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceCorrectedDefectChanged event) {
		sendDefects(event.getDeviceId());
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceReportedDefectConfirmed event) {
		sendDefects(event.getDeviceId());
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceReportedDefectNotConfirmed event) {
		sendDefects(event.getDeviceId());
	}

	private void sendDefects(Integer deviceId) {
		DeviceDefectsDetailsResponse defects = mapper.toResponse(deviceDefectDetailsUseCase.load(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/defects", defects);
	}
}