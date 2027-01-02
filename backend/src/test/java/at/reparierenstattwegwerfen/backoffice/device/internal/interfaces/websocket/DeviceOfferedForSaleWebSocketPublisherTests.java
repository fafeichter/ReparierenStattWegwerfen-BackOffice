package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceOfferedForSaleSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceOfferedForSale;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOfferedForSaleResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceSearchRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceOfferedForSaleWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSearchUseCase searchUseCase = mock(DeviceSearchUseCase.class);
	private final DeviceSearchRestMapper mapper = mock(DeviceSearchRestMapper.class);
	private final DeviceOfferedForSaleWebSocketPublisher publisher =
		new DeviceOfferedForSaleWebSocketPublisher(template, searchUseCase, mapper);

	@Test
	void pushesTheOfferedDeviceToTheOfferedForSaleTopic() {
		DeviceOfferedForSaleSummary summary = DeviceOfferedForSaleSummary.builder().deviceId(7).build();
		DeviceOfferedForSaleResponse response = DeviceOfferedForSaleResponse.builder().deviceId(7).build();
		when(searchUseCase.getDeviceOfferedForSale(7)).thenReturn(summary);
		when(mapper.toOfferedForSaleResponse(summary)).thenReturn(response);

		publisher.on(new DeviceOfferedForSale(Actor.of("tester"), 7, 3, 5));

		verify(template).convertAndSend("/topic/devices/offered-for-sale", (Object) response);
	}

	@Test
	void announcesDevicesThatLeftOfferedForSale() {
		when(searchUseCase.isNoLongerOfferedForSale(5, 6)).thenReturn(true);

		publisher.on(DeviceStatusChanged.builder().actor(Actor.of("tester")).deviceId(7).oldStatusId(5).newStatusId(6).build());

		verify(template).convertAndSend("/topic/devices/offered-for-sale!", 7);
	}

	@Test
	void staysSilentForOtherStatusChanges() {
		when(searchUseCase.isNoLongerOfferedForSale(3, 4)).thenReturn(false);

		publisher.on(DeviceStatusChanged.builder().actor(Actor.of("tester")).deviceId(7).oldStatusId(3).newStatusId(4).build());

		verifyNoInteractions(template);
	}
}