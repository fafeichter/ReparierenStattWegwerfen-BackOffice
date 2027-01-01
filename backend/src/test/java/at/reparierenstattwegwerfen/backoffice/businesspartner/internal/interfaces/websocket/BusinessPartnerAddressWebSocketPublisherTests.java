package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerAddressDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerAddressResponse;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper.BusinessPartnerRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
class BusinessPartnerAddressWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final BusinessPartnerUseCase businessPartnerUseCase = mock(BusinessPartnerUseCase.class);
	private final BusinessPartnerRestMapper mapper = mock(BusinessPartnerRestMapper.class);
	private final BusinessPartnerAddressWebSocketPublisher publisher =
		new BusinessPartnerAddressWebSocketPublisher(template, businessPartnerUseCase, mapper);

	@Test
	void pushesTheCurrentAddress() {
		BusinessPartnerAddressDetails details = BusinessPartnerAddressDetails.builder().id(8).city("Wien").build();
		BusinessPartnerAddressResponse response = BusinessPartnerAddressResponse.builder().id(8).city("Wien").build();
		when(businessPartnerUseCase.getAddress(9)).thenReturn(details);
		when(mapper.toAddressResponse(details)).thenReturn(response);

		publisher.on(BusinessPartnerAddressChanged.builder()
			.actor(Actor.of("tester")).businessPartnerId(9).businessPartnerAddressId(8).build());

		verify(template).convertAndSend("/topic/businesspartner/9/address", (Object) response);
	}
}