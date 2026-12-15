package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.activity.BusinessPartnerActivityView;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.activity.BusinessPartnerActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerActivityResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 09.12.2026
 */
@Component
@RequiredArgsConstructor
public class BusinessPartnerActivityWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final BusinessPartnerActivityUseCase businessPartnerActivityUseCase;
	private final BusinessPartnerRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(BusinessPartnerActivityCreated event) {
		BusinessPartnerActivityView activity = businessPartnerActivityUseCase
			.getActivity(event.getBusinessPartnerActivityId());
		BusinessPartnerActivityResponse response = mapper.toActivityResponse(activity);

		template.convertAndSend("/topic/businesspartner/" + activity.getBusinessPartnerId() + "/activities", response);
	}
}