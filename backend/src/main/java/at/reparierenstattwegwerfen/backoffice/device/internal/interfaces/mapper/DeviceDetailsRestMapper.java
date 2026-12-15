package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartners;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying.DeviceBuyingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects.DeviceDefectsDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details.DeviceBaseDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingAccessories;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.*;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper(uses = NamedIdRestMapper.class)
public interface DeviceDetailsRestMapper {

	DeviceBaseDetailsResponse toResponse(DeviceBaseDetails details);

	DeviceBuyingDetailsResponse toResponse(DeviceBuyingDetails details);

	DeviceSellingDetailsResponse toResponse(DeviceSellingDetails details);

	DeviceSellingAccessoriesResponse toResponse(DeviceSellingAccessories accessories);

	DeviceDefectsDetailsResponse toResponse(DeviceDefectsDetails details);

	DeviceBusinessPartnersResponse toResponse(DeviceBusinessPartners businessPartners);
}