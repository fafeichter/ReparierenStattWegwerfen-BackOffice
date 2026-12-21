package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelStorageApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceModelLookupTests {

	private final ModelApi modelApi = mock(ModelApi.class);
	private final ModelAppleSiliconApi appleSiliconApi = mock(ModelAppleSiliconApi.class);
	private final ModelUnifiedMemoryApi unifiedMemoryApi = mock(ModelUnifiedMemoryApi.class);
	private final ModelStorageApi storageApi = mock(ModelStorageApi.class);
	private final DeviceModelLookup lookup = new DeviceModelLookup(modelApi, appleSiliconApi, unifiedMemoryApi,
		storageApi);

	private static Device device(HardwareConfig hardwareConfig) {
		return Device.reconstitute().id(7).modelId(ModelId.of(2)).hardwareConfig(hardwareConfig).build();
	}

	@Test
	void resolvesTheModelAndEveryConfiguredHardwarePart() {
		when(modelApi.getModel(ModelId.of(2))).thenReturn(new NamedIdRef(2, "MacBook Pro"));
		when(appleSiliconApi.getAppleSilicon(11)).thenReturn(new NamedIdRef(11, "M3 Pro"));
		when(unifiedMemoryApi.getUnifiedMemory(12)).thenReturn(new NamedIdRef(12, "18 GB"));
		when(storageApi.getStorage(13)).thenReturn(new NamedIdRef(13, "512 GB"));
		Device device = device(new HardwareConfig(11, 12, 13, 14));

		assertThat(lookup.model(device)).isEqualTo(new NamedIdRef(2, "MacBook Pro"));
		assertThat(lookup.appleSilicon(device)).isEqualTo(new NamedIdRef(11, "M3 Pro"));
		assertThat(lookup.unifiedMemory(device)).isEqualTo(new NamedIdRef(12, "18 GB"));
		assertThat(lookup.storage(device)).isEqualTo(new NamedIdRef(13, "512 GB"));
	}

	@Test
	void unconfiguredHardwarePartsAreNotLookedUp() {
		Device device = device(null);

		assertThat(lookup.appleSilicon(device)).isNull();
		assertThat(lookup.unifiedMemory(device)).isNull();
		assertThat(lookup.storage(device)).isNull();
		verifyNoInteractions(appleSiliconApi, unifiedMemoryApi, storageApi);
	}
}