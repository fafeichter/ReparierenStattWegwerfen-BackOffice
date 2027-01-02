package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceSearchServiceTests {

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceSearchService service = new DeviceSearchService(deviceRepository,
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
	void knowsInWhichListADeviceIs() {
		when(deviceRepository.getStatusId(DeviceId.of(7))).thenReturn(1, 2, 5, 6, 6, 6);

		assertThat(service.isDeviceOrdered(7)).isTrue();
		assertThat(service.isDeviceToFinish(7)).isTrue();
		assertThat(service.isDeviceOfferedForSale(7)).isTrue();
		assertThat(service.isDeviceOrdered(7)).isFalse();
		assertThat(service.isDeviceToFinish(7)).isFalse();
		assertThat(service.isDeviceOfferedForSale(7)).isFalse();
	}

	@Test
	void isNoLongerToFinishOnlyWhenMovingOutOfToFinishStatuses() {
		assertThat(service.isNoLongerToFinish(2, 5)).isTrue();
		assertThat(service.isNoLongerToFinish(3, 4)).isFalse();
		assertThat(service.isNoLongerToFinish(1, 2)).isFalse();
		assertThat(service.isNoLongerToFinish(null, 5)).isFalse();
	}

	@Test
	void isNoLongerOrderedOnlyWhenMovingOutOfCreatedStatus() {
		assertThat(service.isNoLongerOrdered(1, 2)).isTrue();
		assertThat(service.isNoLongerOrdered(1, 1)).isFalse();
		assertThat(service.isNoLongerOrdered(2, 3)).isFalse();
		assertThat(service.isNoLongerOrdered(null, 2)).isFalse();
	}

	@Test
	void isNoLongerOfferedForSaleOnlyWhenMovingOutOfOfferedStatus() {
		assertThat(service.isNoLongerOfferedForSale(5, 6)).isTrue();
		assertThat(service.isNoLongerOfferedForSale(5, 5)).isFalse();
		assertThat(service.isNoLongerOfferedForSale(6, 3)).isFalse();
		assertThat(service.isNoLongerOfferedForSale(null, 6)).isFalse();
	}
}