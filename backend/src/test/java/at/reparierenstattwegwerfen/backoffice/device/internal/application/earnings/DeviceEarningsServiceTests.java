package at.reparierenstattwegwerfen.backoffice.device.internal.application.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceEarningsServiceTests {

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceInstalledSparePartRepository sparePartRepository =
		mock(DeviceInstalledSparePartRepository.class);
	private final DeviceEarningsService service = new DeviceEarningsService(deviceRepository, sparePartRepository);

	@Test
	void anUnsoldDeviceEarnsMinusPurchasePriceAndSpareParts() {
		Device device = Device.reconstitute().id(7).purchasePrice(Money.of("450")).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		when(sparePartRepository.findAllByDeviceId(DeviceId.of(7))).thenReturn(List.of(
			DeviceInstalledSparePart.reconstitute().id(1).priceNet(Money.of("50")).build()));

		assertThat(service.getDeviceEarnings(7)).isEqualByComparingTo("-500");
	}
}