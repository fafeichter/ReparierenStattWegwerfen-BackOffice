package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 02.01.2027
 */
class DeviceOfferedForSaleTotalCostWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");
	private static final BigDecimal TOTAL_COST = new BigDecimal("779.89");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSearchUseCase searchUseCase = mock(DeviceSearchUseCase.class);
	private final DeviceOfferedForSaleTotalCostWebSocketPublisher publisher =
		new DeviceOfferedForSaleTotalCostWebSocketPublisher(template, searchUseCase);

	@BeforeEach
	void setUp() {
		when(searchUseCase.getTotalCostOfDevicesOfferedForSale()).thenReturn(TOTAL_COST);
	}

	@Test
	void pushesTheTotalCostWhenADeviceLeavesTheList() {
		when(searchUseCase.isNoLongerOfferedForSale(5, 6)).thenReturn(true);

		publisher.on(DeviceStatusChanged.builder().actor(ACTOR).deviceId(7).oldStatusId(5).newStatusId(6).build());

		verify(template).convertAndSend("/topic/devices/offered-for-sale/total-cost", (Object) TOTAL_COST);
	}

	@Test
	void pushesTheTotalCostWhenADeviceJoinsTheList() {
		when(searchUseCase.isDeviceOfferedForSale(7)).thenReturn(true);

		publisher.on(DeviceStatusChanged.builder().actor(ACTOR).deviceId(7).oldStatusId(8).newStatusId(9).build());

		verify(template).convertAndSend("/topic/devices/offered-for-sale/total-cost", (Object) TOTAL_COST);
	}

	@Test
	void pushesTheTotalCostWhenSparePartsOfAListedDeviceChange() {
		when(searchUseCase.isDeviceOfferedForSale(7)).thenReturn(true);

		publisher.on(DeviceSparePartAdded.builder().actor(ACTOR).deviceId(7).deviceSparePartId(3).build());
		publisher.on(DeviceSparePartDeleted.builder().actor(ACTOR).deviceId(7).oldDeviceSparePartId(3).build());

		verify(template, times(2)).convertAndSend("/topic/devices/offered-for-sale/total-cost", (Object) TOTAL_COST);
	}

	@Test
	void staysSilentForDevicesOutsideTheList() {
		publisher.on(DeviceStatusChanged.builder().actor(ACTOR).deviceId(7).oldStatusId(8).newStatusId(9).build());
		publisher.on(DeviceSparePartAdded.builder().actor(ACTOR).deviceId(7).deviceSparePartId(3).build());
		publisher.on(DeviceSparePartDeleted.builder().actor(ACTOR).deviceId(7).oldDeviceSparePartId(3).build());

		verifyNoInteractions(template);
	}
}