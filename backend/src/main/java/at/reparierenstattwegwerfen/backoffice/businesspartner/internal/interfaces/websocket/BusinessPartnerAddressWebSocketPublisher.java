package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerAddressResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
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
public class BusinessPartnerAddressWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final BusinessPartnerUseCase businessPartnerUseCase;
	private final BusinessPartnerRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(BusinessPartnerAddressChanged event) {
		Integer businessPartnerId = event.getBusinessPartnerId();
		BusinessPartnerAddressResponse address = mapper.toAddressResponse(businessPartnerUseCase.getAddress(businessPartnerId));

		template.convertAndSend("/topic/businesspartner/" + businessPartnerId + "/address", address);
	}
}