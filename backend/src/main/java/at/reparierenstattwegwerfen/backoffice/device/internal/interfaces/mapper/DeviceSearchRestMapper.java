package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface DeviceSearchRestMapper {

	NamedIdResponse toNamedIdResponse(NamedIdRef ref);

	DeviceResponse toDeviceResponse(DeviceSummary summary);

	DeviceOrderedResponse toOrderedResponse(DeviceOrderedSummary item);

	List<DeviceOrderedResponse> toOrderedResponses(List<DeviceOrderedSummary> items);

	DeviceOfferedForSaleResponse toOfferedForSaleResponse(DeviceOfferedForSaleSummary item);

	List<DeviceOfferedForSaleResponse> toOfferedForSaleResponses(List<DeviceOfferedForSaleSummary> items);

	DeviceToFinishResponse toToFinishResponse(DeviceToFinishSummary item);

	List<DeviceToFinishResponse> toToFinishResponses(List<DeviceToFinishSummary> items);

	@Mapping(target = "isEndstatus", source = "endstatus")
	@Mapping(target = "deviceStatusClassification", source = "classification")
	DeviceToFinishResponse.DeviceStatusResponse toStatusResponse(DeviceToFinishSummary.Status status);

	DevicesOrderedResponse toDevicesOrderedResponse(DeviceListSummary<DeviceOrderedSummary> list);

	DevicesToFinishResponse toDevicesToFinishResponse(DeviceListSummary<DeviceToFinishSummary> list);

	DevicesOfferedForSaleResponse toDevicesOfferedForSaleResponse(DeviceListSummary<DeviceOfferedForSaleSummary> list);
}