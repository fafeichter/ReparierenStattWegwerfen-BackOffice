package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.UpdateBatteryHealthCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner.CreateBusinessPartnerCompanyBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner.CreateBusinessPartnerPersonBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.creation.CreateNewDeviceCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.defects.UpdateDeviceDefectsCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware.UpdateHardwareConfigCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.SetDeviceSellingDetailsCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.UpdateDeviceSellingAccessoriesCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts.AddDeviceSparePartCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.*;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface DeviceCommandRestMapper {

	UpdateBatteryHealthCommand toCommand(BatteryHealthRequest request);

	CreateNewDeviceCommand toCommand(CreateNewDeviceRequest request);

	AddDeviceSparePartCommand toCommand(CreateDeviceSparePartRequest request);

	UpdateDeviceDefectsCommand toCommand(DeviceDefectsRequest request);

	SetDeviceSellingDetailsCommand toCommand(DeviceSellingRequest request);

	UpdateDeviceSellingAccessoriesCommand toCommand(DeviceSellingAccessoriesRequest request);

	UpdateHardwareConfigCommand toCommand(UpdateHardwareConfigRequest request);

	CreateBusinessPartnerPersonBuyerCommand toCommand(CreateBusinessPartnerPersonBuyerRequest request);

	CreateBusinessPartnerCompanyBuyerCommand toCommand(CreateBusinessPartnerCompanyBuyerRequest request);
}