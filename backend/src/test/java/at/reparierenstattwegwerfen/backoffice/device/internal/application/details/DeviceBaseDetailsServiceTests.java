package at.reparierenstattwegwerfen.backoffice.device.internal.application.details;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTag;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.model.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceBaseDetailsServiceTests {

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceTagRepository tagRepository = mock(DeviceTagRepository.class);
	private final ModelApi modelApi = mock(ModelApi.class);
	private final ModelAppleSiliconApi appleSiliconApi = mock(ModelAppleSiliconApi.class);
	private final ModelUnifiedMemoryApi unifiedMemoryApi = mock(ModelUnifiedMemoryApi.class);
	private final ModelColorApi colorApi = mock(ModelColorApi.class);
	private final ModelStorageApi storageApi = mock(ModelStorageApi.class);
	private final DeviceBaseDetailsService service = new DeviceBaseDetailsService(deviceRepository, tagRepository,
		modelApi, appleSiliconApi, unifiedMemoryApi, colorApi, storageApi);

	@Test
	void assemblesTheDetailsOfAFullyConfiguredDevice() {
		Device device = Device.reconstitute()
			.id(7)
			.modelId(ModelId.of(2))
			.status(DeviceStatus.reconstitute().id(3).code(DeviceStatusCode.IN_REPAIR).name("In repair").build())
			.grade(DeviceGrade.reconstitute().id(1).tier("A").description("Like new").build())
			.hardwareConfig(new HardwareConfig(11, 12, 13, 14))
			.serialNumber(SerialNumber.of("C02ABCDE1234"))
			.batteryHealth(new BatteryHealth(88, 150))
			.batteryStatus(DeviceBatteryStatus.reconstitute()
				.id(1)
				.code(DeviceBatteryStatusCode.NOT_REPLACED)
				.name("Not replaced")
				.build())
			.build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		when(modelApi.getModel(ModelId.of(2))).thenReturn(new NamedIdRef(2, "MacBook Pro"));
		when(modelApi.getModelNumber(ModelId.of(2))).thenReturn("A2918");
		when(modelApi.getTechnicalSpecsUrl(ModelId.of(2))).thenReturn("https://support.apple.com/specs");
		when(appleSiliconApi.getAppleSilicon(11)).thenReturn(new NamedIdRef(11, "M3 Pro"));
		when(unifiedMemoryApi.getUnifiedMemory(12)).thenReturn(new NamedIdRef(12, "18 GB"));
		when(storageApi.getStorage(13)).thenReturn(new NamedIdRef(13, "512 GB"));
		when(colorApi.getColor(14)).thenReturn(new NamedIdRef(14, "Space Black"));
		DeviceTag tag = DeviceTag.reconstitute().id(3).name("Fragile").sortOrder(3).build();
		when(tagRepository.findAllAddedToDevice(DeviceId.of(7))).thenReturn(List.of(tag));

		DeviceBaseDetails details = service.getDeviceBaseDetails(7);

		assertThat(details).isEqualTo(DeviceBaseDetails.builder()
			.deviceId(7)
			.status(new NamedIdRef(3, "In repair"))
			.model(new NamedIdRef(2, "MacBook Pro"))
			.modelNumber("A2918")
			.grade(NamedIdRef.from(device.getGrade()))
			.technicalSpecsUrl("https://support.apple.com/specs")
			.appleSilicon(new NamedIdRef(11, "M3 Pro"))
			.unifiedMemory(new NamedIdRef(12, "18 GB"))
			.storage(new NamedIdRef(13, "512 GB"))
			.color(new NamedIdRef(14, "Space Black"))
			.serialNumber("C02ABCDE1234")
			.batteryMaximumCapacity(88)
			.batteryCycleCount(150)
			.batteryStatus(new NamedIdRef(1, "Not replaced"))
			.tags(List.of(new NamedIdRef(3, "Fragile")))
			.build());
	}

	@Test
	void leavesUnconfiguredPartsEmptyWithoutLookingThemUp() {
		Device device = Device.reconstitute().id(7).modelId(ModelId.of(2)).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		when(tagRepository.findAllAddedToDevice(DeviceId.of(7))).thenReturn(List.of());

		DeviceBaseDetails details = service.getDeviceBaseDetails(7);

		assertThat(details.getStatus()).isNull();
		assertThat(details.getGrade()).isNull();
		assertThat(details.getAppleSilicon()).isNull();
		assertThat(details.getUnifiedMemory()).isNull();
		assertThat(details.getStorage()).isNull();
		assertThat(details.getColor()).isNull();
		assertThat(details.getSerialNumber()).isNull();
		assertThat(details.getBatteryMaximumCapacity()).isNull();
		assertThat(details.getBatteryStatus()).isNull();
		assertThat(details.getTags()).isEmpty();
		verifyNoInteractions(appleSiliconApi, unifiedMemoryApi, colorApi, storageApi);
	}
}