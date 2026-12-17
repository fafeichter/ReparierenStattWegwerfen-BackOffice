package at.reparierenstattwegwerfen.backoffice.device.internal.application.creation;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPlaceholderCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRegistration;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AdUrl;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.CREATED;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceCreationService implements DeviceCreationUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceBatteryStatusRepository deviceBatteryStatusRepository;
	private final DeviceStatusRepository deviceStatusRepository;
	private final BusinessPartnerCreationApi businessPartnerCreationApi;
	private final DomainEventPublisher eventPublisher;

	@Transactional
	@Override
	public Integer createDevice(CreateNewDeviceCommand command, Actor actor) {
		BatteryHealth batteryHealth = new BatteryHealth(command.getBatteryMaximumCapacity(), command.getBatteryCycleCount());

		DeviceRegistration registration = DeviceRegistration.builder()
			.actor(actor)
			.modelId(ModelId.of(command.getModelId()))
			.buyingDate(command.getBuyingDate())
			.url(AdUrl.of(command.getUrl()))
			.createdStatus(deviceStatusRepository.getByCode(CREATED))
			.hardwareConfig(new HardwareConfig(command.getModelAppleSiliconId(),
				command.getModelAppleSiliconUnifiedMemoryId(), command.getModelStorageId(), command.getModelColorId()))
			.batteryHealth(batteryHealth)
			.batteryStatus(resolveBatteryStatus(batteryHealth))
			.serialNumber(SerialNumber.ofNullable(command.getSerialNumber()))
			.purchasePrice(Money.of(command.getPurchasePrice()))
			.reportedDefect(command.getDefect())
			.sellerBusinessPartnerId(createSeller(command))
			.build();

		Device device = Device.register(registration);
		Integer newDeviceId = deviceRepository.save(device).getId();

		eventPublisher.publishEventsOf(device, newDeviceId);

		return newDeviceId;
	}

	private DeviceBatteryStatus resolveBatteryStatus(BatteryHealth batteryHealth) {
		DeviceBatteryStatusCode batteryStatusCode = batteryHealth.determineStatusCode();
		return batteryStatusCode != null ? deviceBatteryStatusRepository.getByCode(batteryStatusCode) : null;
	}

	private BusinessPartnerId createSeller(CreateNewDeviceCommand command) {
		CreateBusinessPartnerPlaceholderCommand placeholder = CreateBusinessPartnerPlaceholderCommand.builder()
			.firstName(command.getBusinessPartnerPlaceholder().getFirstName())
			.lastName(command.getBusinessPartnerPlaceholder().getLastName())
			.build();
		return businessPartnerCreationApi.createBusinessPartnerPlaceholder(placeholder, Actor.system());
	}
}