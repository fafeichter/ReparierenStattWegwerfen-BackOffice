package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.defects.DeviceDefectDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.defects.DeviceDefectsDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceDefectsDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
class DeviceDefectsWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceDefectDetailsUseCase defectDetailsUseCase = mock(DeviceDefectDetailsUseCase.class);
	private final DeviceDetailsRestMapper mapper = mock(DeviceDetailsRestMapper.class);
	private final DeviceDefectsWebSocketPublisher publisher =
		new DeviceDefectsWebSocketPublisher(template, defectDetailsUseCase, mapper);
	private final DeviceDefectsDetailsResponse response = DeviceDefectsDetailsResponse.builder()
		.reportedDefect("Display flickers").reportedDefectConfirmed(false).correctedDefect("Loose cable")
		.build();

	@BeforeEach
	void setUp() {
		DeviceDefectsDetails details = DeviceDefectsDetails.builder()
			.reportedDefect("Display flickers").reportedDefectConfirmed(false).correctedDefect("Loose cable")
			.build();
		when(defectDetailsUseCase.load(7)).thenReturn(details);
		when(mapper.toResponse(details)).thenReturn(response);
	}

	private void verifyDefectsPushed() {
		verify(template).convertAndSend("/topic/devices/7/defects", (Object) response);
	}

	@Test
	void pushesTheDefectsOnReportedDefectChanged() {
		publisher.on(DeviceReportedDefectChanged.builder()
			.actor(ACTOR).deviceId(7).reportedDefect("Display flickers")
			.build());

		verifyDefectsPushed();
	}

	@Test
	void pushesTheDefectsOnCorrectedDefectChanged() {
		publisher.on(DeviceCorrectedDefectChanged.builder()
			.actor(ACTOR).deviceId(7).correctedDefect("Loose cable")
			.build());

		verifyDefectsPushed();
	}

	@Test
	void pushesTheDefectsOnReportedDefectConfirmed() {
		publisher.on(DeviceReportedDefectConfirmed.builder()
			.actor(ACTOR).deviceId(7).reportedDefect("Display flickers")
			.build());

		verifyDefectsPushed();
	}

	@Test
	void pushesTheDefectsOnReportedDefectNotConfirmed() {
		publisher.on(DeviceReportedDefectNotConfirmed.builder()
			.actor(ACTOR).deviceId(7).reportedDefect("Display flickers").correctedDefect("Loose cable")
			.build());

		verifyDefectsPushed();
	}
}