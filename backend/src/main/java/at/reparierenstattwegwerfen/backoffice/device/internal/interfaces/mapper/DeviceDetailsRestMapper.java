package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartnersView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying.DeviceBuyingView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects.DeviceDefectsView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details.DeviceBaseView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingAccessoriesView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingView;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.*;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper(uses = NamedIdRestMapper.class)
public interface DeviceDetailsRestMapper {

	DeviceBaseDetailsResponse toResponse(DeviceBaseView details);

	DeviceBuyingDetailsResponse toResponse(DeviceBuyingView details);

	DeviceSellingDetailsResponse toResponse(DeviceSellingView details);

	DeviceSellingAccessoriesResponse toResponse(DeviceSellingAccessoriesView accessories);

	DeviceDefectsDetailsResponse toResponse(DeviceDefectsView details);

	DeviceBusinessPartnersResponse toResponse(DeviceBusinessPartnersView businessPartners);
}