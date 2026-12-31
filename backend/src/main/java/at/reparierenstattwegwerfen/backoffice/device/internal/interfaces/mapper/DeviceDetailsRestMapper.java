package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.battery.DeviceBatteryHealthDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner.DeviceBusinessPartnersDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.buying.DeviceBuyingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.defects.DeviceDefectsDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.details.DeviceBaseDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingAccessoriesDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.*;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper(uses = NamedIdRestMapper.class)
public interface DeviceDetailsRestMapper {

	DeviceBaseDetailsResponse toResponse(DeviceBaseDetails details);

	DeviceBatteryHealthResponse toResponse(DeviceBatteryHealthDetails details);

	DeviceBuyingDetailsResponse toResponse(DeviceBuyingDetails details);

	DeviceSellingDetailsResponse toResponse(DeviceSellingDetails details);

	DeviceSellingAccessoriesResponse toResponse(DeviceSellingAccessoriesDetails accessories);

	DeviceDefectsDetailsResponse toResponse(DeviceDefectsDetails details);

	DeviceBusinessPartnersResponse toResponse(DeviceBusinessPartnersDetails businessPartners);
}