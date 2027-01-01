package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerNameChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerNameResponse;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
class BusinessPartnerNameWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final BusinessPartnerNameWebSocketPublisher publisher = new BusinessPartnerNameWebSocketPublisher(template);

	@Test
	void pushesTheNewName() {
		BusinessPartnerNameResponse response = BusinessPartnerNameResponse.builder()
			.firstName("Erika").lastName("Musterfrau").build();

		publisher.on(BusinessPartnerNameChanged.builder()
			.actor(Actor.of("tester")).businessPartnerId(9).firstName("Erika").lastName("Musterfrau").build());

		verify(template).convertAndSend("/topic/businesspartner/9/name", (Object) response);
	}
}