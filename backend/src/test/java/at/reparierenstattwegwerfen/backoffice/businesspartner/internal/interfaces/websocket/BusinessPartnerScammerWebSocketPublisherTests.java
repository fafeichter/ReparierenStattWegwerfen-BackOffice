package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerMarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerUnmarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
class BusinessPartnerScammerWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final BusinessPartnerScammerWebSocketPublisher publisher = new BusinessPartnerScammerWebSocketPublisher(template);

	@Test
	void pushesTrueWhenMarkedAsScammer() {
		publisher.on(BusinessPartnerMarkedAsScammer.builder().actor(ACTOR).businessPartnerId(9).build());

		verify(template).convertAndSend("/topic/businesspartner/9/scammer", (Object) true);
	}

	@Test
	void pushesFalseWhenUnmarkedAsScammer() {
		publisher.on(BusinessPartnerUnmarkedAsScammer.builder().actor(ACTOR).businessPartnerId(9).build());

		verify(template).convertAndSend("/topic/businesspartner/9/scammer", (Object) false);
	}
}