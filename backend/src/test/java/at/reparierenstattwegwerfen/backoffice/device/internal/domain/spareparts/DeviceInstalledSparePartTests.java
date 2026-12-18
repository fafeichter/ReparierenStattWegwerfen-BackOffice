package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
class DeviceInstalledSparePartTests {

	private static final Actor ACTOR = Actor.of("tester");

	@Test
	void installRecordsAddedEventWithPersistedId() {
		DeviceInstalledSparePart sparePart = DeviceInstalledSparePart.install(new DeviceId(5), 9, Money.of("12.5"), ACTOR);

		assertThat(sparePart.pullDomainEvents(33)).singleElement().isInstanceOfSatisfying(DeviceSparePartAdded.class,
			event -> {
				assertThat(event.getDeviceId()).isEqualTo(5);
				assertThat(event.getDeviceSparePartId()).isEqualTo(33);
			});
	}

	@Test
	void installRejectsMissingOrNegativePrice() {
		assertThatThrownBy(() -> DeviceInstalledSparePart.install(new DeviceId(5), 9, null, ACTOR))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> DeviceInstalledSparePart.install(new DeviceId(5), 9, Money.of("-0.01"), ACTOR))
			.isInstanceOf(DomainValidationException.class);
	}

	@Test
	void removeRecordsDeletedEventWithExactPrice() {
		DeviceInstalledSparePart sparePart = DeviceInstalledSparePart.reconstitute()
			.id(4).deviceId(new DeviceId(5)).sparePartId(9).priceNet(Money.of("19.99")).build();

		sparePart.remove("Display", ACTOR);

		assertThat(sparePart.pullDomainEvents()).singleElement().isInstanceOfSatisfying(DeviceSparePartDeleted.class,
			event -> assertThat(event.getOldDeviceSparePartPriceNetto()).isEqualByComparingTo("19.99"));
	}
}