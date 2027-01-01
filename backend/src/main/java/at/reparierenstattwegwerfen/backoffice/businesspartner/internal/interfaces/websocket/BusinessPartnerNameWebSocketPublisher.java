package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerNameChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerNameResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding(BusinessPartnerNameResponse.class)
public class BusinessPartnerNameWebSocketPublisher {

	private final SimpMessagingTemplate template;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(BusinessPartnerNameChanged event) {
		BusinessPartnerNameResponse name = BusinessPartnerNameResponse.builder()
			.firstName(event.getFirstName())
			.lastName(event.getLastName())
			.build();

		template.convertAndSend("/topic/businesspartner/" + event.getBusinessPartnerId() + "/name", name);
	}
}