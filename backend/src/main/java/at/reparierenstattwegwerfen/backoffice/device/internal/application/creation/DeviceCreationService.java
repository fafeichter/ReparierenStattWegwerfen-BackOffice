package at.reparierenstattwegwerfen.backoffice.device.internal.application.creation;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPlaceholderCommand;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsSeller;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.creation.CreateNewDeviceCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.creation.DeviceCreationUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation.DeviceBuyingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.SystemUser;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
	private final BusinessPartnerCreationService businessPartnerService;
	private final ApplicationEventPublisher events;

	@Transactional
	@Override
	public Integer createDevice(CreateNewDeviceCommand newDevice, UserDetails actor) {
		Device device = new Device();
		List<AbstractDeviceActivityEvent> deviceEvents = new ArrayList<>();
		List<ApplicationEvent> businessPartnerEvents = new ArrayList<>();
		UserDetails system = SystemUser.get();

		device.setBuyingDate(newDevice.getBuyingDate());
		device.setUrl(newDevice.getUrl());
		device.setStatus(deviceStatusRepository.getDeviceStatusById(1));
		device.setStatusDate(LocalDateTime.now());

		device.setModelId(newDevice.getModelId());

		boolean setAppleSilicon = newDevice.getModelAppleSiliconId() != null;
		boolean setUnifiedMemory = newDevice.getModelAppleSiliconUnifiedMemoryId() != null;
		boolean setModelStorage = newDevice.getModelStorageId() != null;
		boolean setModelColor = newDevice.getModelColorId() != null;
		BatteryHealth batteryHealth = new BatteryHealth(
			newDevice.getBatteryMaximumCapacity(),
			newDevice.getBatteryCycleCount()
		);
		boolean setBatteryMaximumCapacity = batteryHealth.getMaximumCapacity() != null;
		boolean setBatteryCycles = batteryHealth.getCycleCount() != null;
		boolean setBatteryStatus = batteryHealth.determineStatusId() != null;

		if (setAppleSilicon) {
			device.setModelAppleSiliconId(newDevice.getModelAppleSiliconId());
		}

		if (setUnifiedMemory) {
			device.setModelAppleSiliconUnifiedMemoryId(newDevice.getModelAppleSiliconUnifiedMemoryId());
		}

		if (setModelStorage) {
			device.setModelStorageId(newDevice.getModelStorageId());
		}

		if (setModelColor) {
			device.setModelColorId(newDevice.getModelColorId());
		}

		if (setBatteryMaximumCapacity) {
			device.setBatteryMaximumCapacity(batteryHealth.getMaximumCapacity());
		}

		if (setBatteryCycles) {
			device.setBatteryCycleCount(batteryHealth.getCycleCount());
		}

		if (setBatteryStatus) {
			device.setBatteryStatus(deviceBatteryStatusRepository.getBatteryStatusById(batteryHealth.determineStatusId()));
		}

		boolean setSerialNumber = newDevice.getSerialNumber() != null;
		if (setSerialNumber) {
			device.setSerialNumber(newDevice.getSerialNumber());
		}
		device.setPurchasePrice(newDevice.getPurchasePrice());
		device.setReportedDefect(newDevice.getDefect());

		CreateBusinessPartnerPlaceholderCommand businessPartnerPlaceholder = CreateBusinessPartnerPlaceholderCommand.builder()
			.firstName(newDevice.getBusinessPartnerPlaceholder().getFirstName())
			.lastName(newDevice.getBusinessPartnerPlaceholder().getLastName())
			.build();
		Integer sellerBusinessPartnerId = businessPartnerService.createBusinessPartnerPlaceholder(
			businessPartnerPlaceholder, system);
		device.setSellerBusinessPartnerId(sellerBusinessPartnerId);

		Integer newDeviceId = deviceRepository.saveDevice(device).getId();

		DeviceStatusChanged deviceCreatedEvent = new DeviceCreated(this, actor, newDeviceId);
		deviceEvents.add(deviceCreatedEvent);

		DeviceBuyingDateChanged deviceBuyingDateChangedEvent = DeviceBuyingDateChanged.builder()
			.source(this)
			.actor(actor)
			.deviceId(newDeviceId)
			.buyingDate(newDevice.getBuyingDate())
			.build();
		deviceEvents.add(deviceBuyingDateChangedEvent);

		if (setAppleSilicon) {
			DeviceAppleSiliconChanged appleSiliconChanged = DeviceAppleSiliconChanged.builder()
				.source(this)
				.actor(system)
				.deviceId(newDeviceId)
				.modelAppleSiliconId(newDevice.getModelAppleSiliconId())
				.build();
			deviceEvents.add(appleSiliconChanged);
		}

		if (setUnifiedMemory) {
			DeviceUnifiedMemoryChanged unifiedMemoryChangedEvent = DeviceUnifiedMemoryChanged.builder()
				.source(this)
				.actor(system)
				.deviceId(newDeviceId)
				.modelUnifiedMemoryId(newDevice.getModelAppleSiliconUnifiedMemoryId())
				.build();
			deviceEvents.add(unifiedMemoryChangedEvent);
		}

		if (setModelStorage) {
			DeviceStorageChanged storageChangedEvent = DeviceStorageChanged.builder()
				.source(this)
				.actor(system)
				.deviceId(newDeviceId)
				.modelStorageId(newDevice.getModelStorageId())
				.build();
			deviceEvents.add(storageChangedEvent);
		}

		if (setModelColor) {
			DeviceColorChanged deviceColorChangedEvent = DeviceColorChanged.builder()
				.source(this)
				.actor(system)
				.deviceId(newDeviceId)
				.modelColorId(newDevice.getModelColorId())
				.build();
			deviceEvents.add(deviceColorChangedEvent);
		}

		if (setBatteryMaximumCapacity || setBatteryCycles) {
			DeviceBatteryHealthChanged batteryHealthChangedEvent = DeviceBatteryHealthChanged.builder()
				.source(this)
				.actor(system)
				.deviceId(newDeviceId)
				.maximumCapacity(batteryHealth.getMaximumCapacity())
				.cycleCount(batteryHealth.getCycleCount())
				.build();
			deviceEvents.add(batteryHealthChangedEvent);
		}

		if (setBatteryStatus) {
			DeviceBatteryStatusChanged deviceBatteryStatusChangedEvent = DeviceBatteryStatusChanged.builder()
				.source(this)
				.actor(system)
				.deviceId(newDeviceId)
				.newBatteryStatusId(batteryHealth.determineStatusId())
				.build();
			deviceEvents.add(deviceBatteryStatusChangedEvent);
		}

		if (setSerialNumber) {
			DeviceSerialNumberChanged serialNumberChangedEvent = DeviceSerialNumberChanged.builder()
				.source(this)
				.actor(system)
				.deviceId(newDeviceId)
				.serialNumber(newDevice.getSerialNumber())
				.build();
			deviceEvents.add(serialNumberChangedEvent);
		}

		DeviceReportedDefectChanged reportedDefectChangedEvent = DeviceReportedDefectChanged.builder()
			.source(this)
			.actor(system)
			.deviceId(newDeviceId)
			.reportedDefect(newDevice.getDefect())
			.build();
		deviceEvents.add(reportedDefectChangedEvent);

		DeviceBusinessPartnerSetAsSeller businessPartnerSetAsSellerEvent = DeviceBusinessPartnerSetAsSeller.builder()
			.source(this)
			.actor(system)
			.sellerBusinessPartnerId(sellerBusinessPartnerId)
			.deviceId(newDeviceId)
			.build();
		businessPartnerEvents.add(businessPartnerSetAsSellerEvent);

		deviceEvents.forEach(events::publishEvent);
		businessPartnerEvents.forEach(events::publishEvent);

		return newDeviceId;
	}
}