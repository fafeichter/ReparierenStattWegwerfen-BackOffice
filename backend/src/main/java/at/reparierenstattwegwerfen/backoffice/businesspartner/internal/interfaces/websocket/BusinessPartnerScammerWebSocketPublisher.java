package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerMarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerUnmarkedAsScammer;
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
public class BusinessPartnerScammerWebSocketPublisher {

	private final SimpMessagingTemplate template;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(BusinessPartnerMarkedAsScammer event) {
		sendScammer(event.getBusinessPartnerId(), true);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(BusinessPartnerUnmarkedAsScammer event) {
		sendScammer(event.getBusinessPartnerId(), false);
	}

	private void sendScammer(Integer businessPartnerId, Boolean scammer) {
		template.convertAndSend("/topic/businesspartner/" + businessPartnerId + "/scammer", scammer);
	}
}