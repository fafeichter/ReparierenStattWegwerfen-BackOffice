package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerActivityDto;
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
	private final BusinessPartnerActivityRepository businessPartnerActivityRepository;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(BusinessPartnerActivityCreated event) {
		BusinessPartnerActivity businessPartnerActivity = businessPartnerActivityRepository.getBusinessPartnerActivityById(event.getBusinessPartnerActivityId());

		BusinessPartnerActivityDto businessPartnerActivityDto = BusinessPartnerActivityDto.builder()
			.businessPartnerActivityId(event.getBusinessPartnerActivityId())
			.action(businessPartnerActivity.getActivityType().getName())
			.value(businessPartnerActivity.getName())
			.actor(businessPartnerActivity.getActor())
			.date(businessPartnerActivity.getDate())
			.build();

		template.convertAndSend("/topic/businesspartner/" + businessPartnerActivity.getBusinessPartnerId() + "/activities",
			businessPartnerActivityDto);
	}
}