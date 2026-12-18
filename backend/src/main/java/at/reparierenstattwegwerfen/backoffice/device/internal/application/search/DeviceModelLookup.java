package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelStorageApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceModelLookup {

	private final ModelApi modelApi;
	private final ModelAppleSiliconApi modelAppleSiliconApi;
	private final ModelUnifiedMemoryApi modelUnifiedMemoryApi;
	private final ModelStorageApi modelStorageApi;

	public NamedIdRef model(Device device) {
		return modelApi.getModel(device.getModelId());
	}

	public NamedIdRef appleSilicon(Device device) {
		return Optional.ofNullable(device.getHardwareConfig().getAppleSiliconId())
			.map(modelAppleSiliconApi::getAppleSilicon)
			.orElse(null);
	}

	public NamedIdRef unifiedMemory(Device device) {
		return Optional.ofNullable(device.getHardwareConfig().getAppleSiliconUnifiedMemoryId())
			.map(modelUnifiedMemoryApi::getUnifiedMemory)
			.orElse(null);
	}

	public NamedIdRef storage(Device device) {
		return Optional.ofNullable(device.getHardwareConfig().getStorageId())
			.map(modelStorageApi::getStorage)
			.orElse(null);
	}
}