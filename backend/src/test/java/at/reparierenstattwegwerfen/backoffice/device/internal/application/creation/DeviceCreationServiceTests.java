package at.reparierenstattwegwerfen.backoffice.device.internal.application.creation;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPlaceholderCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceCreationServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceBatteryStatusRepository batteryStatusRepository = mock(DeviceBatteryStatusRepository.class);
	private final DeviceStatusRepository statusRepository = mock(DeviceStatusRepository.class);
	private final BusinessPartnerCreationApi businessPartnerCreationApi = mock(BusinessPartnerCreationApi.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceCreationService service = new DeviceCreationService(deviceRepository, batteryStatusRepository,
		statusRepository, businessPartnerCreationApi, new DomainEventPublisher(applicationEventPublisher));

	private static CreateNewDeviceCommand.CreateNewDeviceCommandBuilder command() {
		return CreateNewDeviceCommand.builder()
			.businessPartnerPlaceholder(CreateNewDeviceCommand.BusinessPartnerPlaceholder.builder()
				.firstName("Erika")
				.lastName("Musterfrau")
				.build())
			.url("https://www.willhaben.at/iad/object?adId=1")
			.modelId(2)
			.purchasePrice(new BigDecimal("450"))
			.buyingDate(LocalDate.of(2026, 11, 2))
			.defect("Display flickers");
	}

	@BeforeEach
	void setUp() {
		when(statusRepository.getByCode(DeviceStatusCode.CREATED)).thenReturn(
			DeviceStatus.reconstitute().id(1).code(DeviceStatusCode.CREATED).name("Created").build());
		when(businessPartnerCreationApi.createBusinessPartnerPlaceholder(any(), any()))
			.thenReturn(BusinessPartnerId.of(21));
		when(deviceRepository.save(any(Device.class))).thenReturn(Device.reconstitute().id(11).build());
	}

	private Device savedDevice() {
		ArgumentCaptor<Device> captor = ArgumentCaptor.forClass(Device.class);
		verify(deviceRepository).save(captor.capture());
		return captor.getValue();
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void createsADeviceWithAllGivenDataAndPublishesTheEventsWithThePersistedId() {
		when(batteryStatusRepository.getByCode(DeviceBatteryStatusCode.NOT_REPLACED)).thenReturn(
			DeviceBatteryStatus.reconstitute().id(3).code(DeviceBatteryStatusCode.NOT_REPLACED).build());

		Integer deviceId = service.createDevice(command()
			.modelColorId(14)
			.modelAppleSiliconId(11)
			.modelAppleSiliconUnifiedMemoryId(12)
			.modelStorageId(13)
			.serialNumber("C02ABCDE1234")
			.batteryMaximumCapacity(90)
			.batteryCycleCount(100)
			.build(), ACTOR);

		assertThat(deviceId).isEqualTo(11);
		Device device = savedDevice();
		assertThat(device.getModelId()).isEqualTo(ModelId.of(2));
		assertThat(device.getUrl()).isEqualTo(AdUrl.of("https://www.willhaben.at/iad/object?adId=1"));
		assertThat(device.getBuyingDate()).isEqualTo(LocalDate.of(2026, 11, 2));
		assertThat(device.getStatus().getCode()).isEqualTo(DeviceStatusCode.CREATED);
		assertThat(device.getHardwareConfig()).isEqualTo(new HardwareConfig(11, 12, 13, 14));
		assertThat(device.getSerialNumber()).isEqualTo(SerialNumber.of("C02ABCDE1234"));
		assertThat(device.getBatteryHealth()).isEqualTo(new BatteryHealth(90, 100));
		assertThat(device.getBatteryStatus().getId()).isEqualTo(3);
		assertThat(device.getPurchasePrice()).isEqualTo(Money.of("450"));
		assertThat(device.getDefects().getReportedDefect()).isEqualTo("Display flickers");
		assertThat(device.getSellerBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(21));
		List<Object> events = publishedEvents();
		assertThat(events).hasSize(11);
		assertThat(events.getFirst()).isInstanceOf(DeviceCreated.class);
		assertThat(((DeviceCreated) events.getFirst()).getDeviceId()).isEqualTo(11);
	}

	@Test
	void createsADeviceWithoutOptionalDataAndWithoutBatteryStatus() {
		Integer deviceId = service.createDevice(command().build(), ACTOR);

		assertThat(deviceId).isEqualTo(11);
		Device device = savedDevice();
		assertThat(device.getHardwareConfig()).isEqualTo(HardwareConfig.none());
		assertThat(device.getSerialNumber()).isNull();
		assertThat(device.getBatteryStatus()).isNull();
		verifyNoInteractions(batteryStatusRepository);
		assertThat(publishedEvents()).hasSize(4);
	}

	@Test
	void theSellerIsCreatedAsPlaceholderBySystem() {
		service.createDevice(command().build(), ACTOR);

		ArgumentCaptor<CreateBusinessPartnerPlaceholderCommand> placeholder =
			ArgumentCaptor.forClass(CreateBusinessPartnerPlaceholderCommand.class);
		ArgumentCaptor<Actor> actor = ArgumentCaptor.forClass(Actor.class);
		verify(businessPartnerCreationApi).createBusinessPartnerPlaceholder(placeholder.capture(), actor.capture());
		assertThat(placeholder.getValue().getFirstName()).isEqualTo("Erika");
		assertThat(placeholder.getValue().getLastName()).isEqualTo("Musterfrau");
		assertThat(actor.getValue()).isEqualTo(Actor.system());
	}
}