package at.reparierenstattwegwerfen.backoffice.device.internal.application.defects;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceDefects;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceDefectDetailsServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceDefectDetailsService service = new DeviceDefectDetailsService(deviceRepository,
		new DomainEventPublisher(applicationEventPublisher));

	private Device deviceWithDefect(String reportedDefect, DefectConfirmation confirmation, String correctedDefect) {
		Device device = Device.reconstitute()
			.id(7)
			.defects(new DeviceDefects(reportedDefect, confirmation, correctedDefect))
			.build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void loadsTheDefectDetailsWithTheConfirmationAsNullableBoolean() {
		when(deviceRepository.getDefects(DeviceId.of(7)))
			.thenReturn(new DeviceDefects("Display flickers", DefectConfirmation.NOT_CONFIRMED, "Loose cable"));

		assertThat(service.load(7)).isEqualTo(DeviceDefectsDetails.builder()
			.reportedDefect("Display flickers")
			.reportedDefectConfirmed(false)
			.correctedDefect("Loose cable")
			.build());
	}

	@Test
	void unknownConfirmationIsLoadedAsNull() {
		when(deviceRepository.getDefects(DeviceId.of(7)))
			.thenReturn(new DeviceDefects("Display flickers", DefectConfirmation.UNKNOWN, null));

		assertThat(service.load(7).getReportedDefectConfirmed()).isNull();
	}

	@Test
	void changedDefectsAreSavedAndPublished() {
		Device device = deviceWithDefect("Display flickers", DefectConfirmation.UNKNOWN, null);

		service.update(7, UpdateDeviceDefectsCommand.builder().reportedDefect("Keyboard broken").build(), ACTOR);

		assertThat(device.getDefects().getReportedDefect()).isEqualTo("Keyboard broken");
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).hasAtLeastOneElementOfType(DeviceReportedDefectChanged.class);
	}

	@Test
	void unchangedDefectsAreNotSaved() {
		deviceWithDefect("Display flickers", DefectConfirmation.UNKNOWN, null);

		service.update(7, UpdateDeviceDefectsCommand.builder().reportedDefect("Display flickers").build(), ACTOR);

		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}

	@Test
	void confirmingTheReportedDefectIsAlwaysSavedAndPublished() {
		Device device = deviceWithDefect("Display flickers", DefectConfirmation.UNKNOWN, null);

		service.confirmReportedDefect(7, ACTOR);

		assertThat(device.getDefects().getConfirmation()).isEqualTo(DefectConfirmation.CONFIRMED);
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceReportedDefectConfirmed.class);
	}
}