package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.activity.BusinessPartnerActivityDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.activity.BusinessPartnerActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerActivityResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class BusinessPartnerActivityWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final BusinessPartnerActivityUseCase activityUseCase = mock(BusinessPartnerActivityUseCase.class);
	private final BusinessPartnerRestMapper mapper = mock(BusinessPartnerRestMapper.class);
	private final BusinessPartnerActivityWebSocketPublisher publisher =
		new BusinessPartnerActivityWebSocketPublisher(template, activityUseCase, mapper);

	@Test
	void pushesTheCreatedActivityToTheActivitiesTopicOfTheBusinessPartner() {
		BusinessPartnerActivityDetails details = BusinessPartnerActivityDetails.builder()
			.businessPartnerActivityId(3).businessPartnerId(9).build();
		BusinessPartnerActivityResponse response = mock(BusinessPartnerActivityResponse.class);
		when(activityUseCase.getActivity(3)).thenReturn(details);
		when(mapper.toActivityResponse(details)).thenReturn(response);

		publisher.on(BusinessPartnerActivityCreated.builder().businessPartnerActivityId(3).build());

		verify(template).convertAndSend("/topic/businesspartner/9/activities", (Object) response);
	}
}