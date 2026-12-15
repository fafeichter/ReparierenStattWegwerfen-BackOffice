package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.UpdateBatteryHealthCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.CreateBusinessPartnerCompanyBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.CreateBusinessPartnerPersonBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.creation.CreateNewDeviceCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects.UpdateDeviceDefectsCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.hardware.UpdateHardwareConfigCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.SetDeviceSellingDetailsCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.UpdateDeviceSellingAccessoriesCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts.AddDeviceSparePartCommand;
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

	CreateNewDeviceCommand.BusinessPartnerPlaceholder toPlaceholderCommand(
		CreateNewDeviceRequest.BusinessPartnerPlaceholderRequest request);

	AddDeviceSparePartCommand toCommand(CreateDeviceSparePartRequest request);

	UpdateDeviceDefectsCommand toCommand(DeviceDefectsRequest request);

	SetDeviceSellingDetailsCommand toCommand(DeviceSellingRequest request);

	UpdateDeviceSellingAccessoriesCommand toCommand(DeviceSellingAccessoriesRequest request);

	UpdateHardwareConfigCommand toCommand(UpdateHardwareConfigRequest request);

	CreateBusinessPartnerPersonBuyerCommand toCommand(CreateBusinessPartnerPersonBuyerRequest request);

	CreateBusinessPartnerPersonBuyerCommand.Person toPersonCommand(
		CreateBusinessPartnerPersonBuyerRequest.PersonRequest request);

	CreateBusinessPartnerPersonBuyerCommand.Address toPersonAddressCommand(
		CreateBusinessPartnerPersonBuyerRequest.AddressRequest request);

	CreateBusinessPartnerCompanyBuyerCommand toCommand(CreateBusinessPartnerCompanyBuyerRequest request);

	CreateBusinessPartnerCompanyBuyerCommand.Company toCompanyCommand(
		CreateBusinessPartnerCompanyBuyerRequest.CompanyRequest request);

	CreateBusinessPartnerCompanyBuyerCommand.ContactPerson toContactPersonCommand(
		CreateBusinessPartnerCompanyBuyerRequest.ContactPersonRequest request);

	CreateBusinessPartnerCompanyBuyerCommand.Address toCompanyAddressCommand(
		CreateBusinessPartnerCompanyBuyerRequest.AddressRequest request);
}