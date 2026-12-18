package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceSearchServiceTests {

	private final DeviceSearchService service = new DeviceSearchService(mock(DeviceRepository.class),
		null, mock(DeviceActivityRepository.class), mock(DeviceInstalledSparePartRepository.class), statusRepository());

	private static DeviceStatusRepository statusRepository() {
		DeviceStatusRepository repository = mock(DeviceStatusRepository.class);
		for (DeviceStatusCode code : DeviceStatusCode.values()) {
			int id = code.ordinal() + 1;
			when(repository.getById(id)).thenReturn(DeviceStatus.reconstitute().id(id).code(code).build());
		}
		return repository;
	}

	@Test
	void hasLeftToFinishOnlyWhenMovingOutOfToFinishStatuses() {
		assertThat(service.hasLeftToFinish(2, 5)).isTrue();
		assertThat(service.hasLeftToFinish(3, 4)).isFalse();
		assertThat(service.hasLeftToFinish(1, 2)).isFalse();
		assertThat(service.hasLeftToFinish(null, 5)).isFalse();
	}

	@Test
	void hasLeftOrderedOnlyForCreatedStatus() {
		assertThat(service.hasLeftOrdered(1)).isTrue();
		assertThat(service.hasLeftOrdered(2)).isFalse();
		assertThat(service.hasLeftOrdered(null)).isFalse();
	}

	@Test
	void hasLeftOfferedForSaleOnlyForOfferedStatus() {
		assertThat(service.hasLeftOfferedForSale(5)).isTrue();
		assertThat(service.hasLeftOfferedForSale(6)).isFalse();
		assertThat(service.hasLeftOfferedForSale(null)).isFalse();
	}
}