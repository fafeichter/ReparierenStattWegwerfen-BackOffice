package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AdUrl;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceRegistration {
	Actor actor;
	ModelId modelId;
	LocalDate buyingDate;
	AdUrl url;
	DeviceStatus createdStatus;
	HardwareConfig hardwareConfig;
	BatteryHealth batteryHealth;
	DeviceBatteryStatus batteryStatus;
	SerialNumber serialNumber;
	Money purchasePrice;
	String reportedDefect;
	BusinessPartnerId sellerBusinessPartnerId;
}