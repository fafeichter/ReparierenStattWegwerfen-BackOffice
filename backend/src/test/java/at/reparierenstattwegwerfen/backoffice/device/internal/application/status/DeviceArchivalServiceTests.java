package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.ARCHIVED;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.SOLD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DeviceArchivalServiceTests {

	private static final LocalDate CUTOFF = LocalDate.of(2025, 12, 17);

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceStatusRepository statusRepository = mock(DeviceStatusRepository.class);
	private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
	private DeviceArchivalService service;

	private static Device sold(int id) {
		return Device.reconstitute().id(id).status(DeviceStatus.reconstitute().id(6).code(SOLD).build()).build();
	}

	@BeforeEach
	void setUp() {
		service = new DeviceArchivalService(deviceRepository, statusRepository,
			new DomainEventPublisher(mock(ApplicationEventPublisher.class)), new TransactionTemplate(transactionManager));
		when(statusRepository.getByCode(ARCHIVED)).thenReturn(DeviceStatus.reconstitute().id(9).code(ARCHIVED).build());
		when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	void archivesEveryDeviceInItsOwnTransactionAndContinuesAfterAFailure() {
		when(deviceRepository.findIdsToArchive(CUTOFF))
			.thenReturn(List.of(new DeviceId(1), new DeviceId(2), new DeviceId(3)));
		when(deviceRepository.getById(new DeviceId(1))).thenReturn(sold(1));
		when(deviceRepository.getById(new DeviceId(2))).thenThrow(new IllegalStateException("broken"));
		when(deviceRepository.getById(new DeviceId(3))).thenReturn(sold(3));

		int archived = service.archiveDevicesSoldBefore(CUTOFF);

		assertThat(archived).isEqualTo(2);
		verify(deviceRepository, times(2)).save(any(Device.class));
		verify(transactionManager, times(4)).getTransaction(any());
		verify(transactionManager, times(1)).rollback(any());
	}

	@Test
	void nothingToArchive() {
		when(deviceRepository.findIdsToArchive(CUTOFF)).thenReturn(List.of());

		assertThat(service.archiveDevicesSoldBefore(CUTOFF)).isZero();
		verify(deviceRepository, never()).save(any());
	}

	@Test
	void archivesDevicesSoldMoreThanOneYearAgo() {
		assertThat(DeviceArchivalService.ARCHIVE_SOLD_DEVICES_AFTER).isEqualTo(Period.ofYears(1));
	}

	@Test
	void archivesEverythingSoldBeforeOneYearAgo() {
		when(deviceRepository.findIdsToArchive(any(LocalDate.class))).thenReturn(List.of());

		assertThat(service.archiveSoldDevices()).isZero();

		ArgumentCaptor<LocalDate> cutoff = ArgumentCaptor.forClass(LocalDate.class);
		verify(deviceRepository).findIdsToArchive(cutoff.capture());
		LocalDate oneYearAgo = LocalDate.now().minus(DeviceArchivalService.ARCHIVE_SOLD_DEVICES_AFTER);
		assertThat(cutoff.getValue()).isBetween(oneYearAgo.minusDays(1), oneYearAgo.plusDays(1));
	}
}