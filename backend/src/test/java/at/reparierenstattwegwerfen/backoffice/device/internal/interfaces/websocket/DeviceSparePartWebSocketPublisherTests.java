package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts.DeviceSparePartSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts.DeviceSparePartsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSparePartResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
class DeviceSparePartWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");
	private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 3, 9, 45);
	private static final BigDecimal PRICE = new BigDecimal("49.90");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSparePartsUseCase sparePartsUseCase = mock(DeviceSparePartsUseCase.class);
	private final DeviceItemsRestMapper mapper = mock(DeviceItemsRestMapper.class);
	private final DeviceSparePartWebSocketPublisher publisher =
		new DeviceSparePartWebSocketPublisher(template, sparePartsUseCase, mapper);

	@Test
	void pushesTheAddedSparePartToTheSparePartsTopicOfTheDevice() {
		DeviceSparePartSummary summary = DeviceSparePartSummary.builder()
			.deviceSparePartId(5).name("Battery").priceNetto(PRICE).date(DATE).build();
		DeviceSparePartResponse response = DeviceSparePartResponse.builder()
			.deviceSparePartId(5).name("Battery").priceNetto(PRICE).date(DATE).build();
		when(sparePartsUseCase.getDeviceSparePart(5)).thenReturn(summary);
		when(mapper.toSparePartResponse(summary)).thenReturn(response);

		publisher.on(DeviceSparePartAdded.builder().actor(ACTOR).deviceId(7).deviceSparePartId(5).build());

		verify(template).convertAndSend("/topic/devices/7/spare-parts", (Object) response);
	}

	@Test
	void announcesTheIdOfTheDeletedSparePart() {
		publisher.on(DeviceSparePartDeleted.builder()
			.actor(ACTOR)
			.deviceId(7)
			.oldDeviceSparePartId(5)
			.oldDeviceSparePartName("Battery")
			.oldDeviceSparePartPriceNetto(PRICE)
			.build());

		verify(template).convertAndSend("/topic/devices/7/spare-parts!", (Object) 5);
		verifyNoInteractions(sparePartsUseCase);
	}
}