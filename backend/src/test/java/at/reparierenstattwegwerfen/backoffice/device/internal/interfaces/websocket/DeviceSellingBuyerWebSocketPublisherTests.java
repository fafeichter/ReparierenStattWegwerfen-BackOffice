package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingUseCase;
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
 * @since 01.01.2027
 */
class DeviceSellingBuyerWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSellingUseCase sellingUseCase = mock(DeviceSellingUseCase.class);
	private final NamedIdRestMapper mapper = mock(NamedIdRestMapper.class);
	private final DeviceSellingBuyerWebSocketPublisher publisher =
		new DeviceSellingBuyerWebSocketPublisher(template, sellingUseCase, mapper);

	@Test
	void pushesTheAssignedBuyerToItsTopicOfTheDevice() {
		NamedIdRef buyer = new NamedIdRef(22, "Erika Musterfrau");
		NamedIdResponse response = NamedIdResponse.builder().id(22).name("Erika Musterfrau").build();
		when(sellingUseCase.getBuyer(7)).thenReturn(buyer);
		when(mapper.toResponse(buyer)).thenReturn(response);

		publisher.on(DeviceBuyerAssigned.builder().actor(ACTOR).deviceId(7).buyerBusinessPartnerId(22).build());

		verify(template).convertAndSend("/topic/devices/7/selling/buyer", (Object) Optional.of(response));
	}

	@Test
	void pushesAnEmptyValueWhenTheBuyerIsRemoved() {
		when(sellingUseCase.getBuyer(7)).thenReturn(null);

		publisher.on(DeviceBuyerRemoved.builder().actor(ACTOR).deviceId(7).oldBuyerBusinessPartnerId(22).build());

		verify(template).convertAndSend("/topic/devices/7/selling/buyer", (Object) Optional.empty());
	}
}