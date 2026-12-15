package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.DeviceOfferedForSaleItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.DeviceOrderedItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.DeviceSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.DeviceToFinishItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.*;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface DeviceSearchRestMapper {

	NamedIdResponse toNamedIdResponse(NamedIdRef ref);

	DeviceResponse toDeviceResponse(DeviceSummary summary);

	DeviceOrderedResponse toOrderedResponse(DeviceOrderedItem item);

	List<DeviceOrderedResponse> toOrderedResponses(List<DeviceOrderedItem> items);

	DeviceOfferedForSaleResponse toOfferedForSaleResponse(DeviceOfferedForSaleItem item);

	List<DeviceOfferedForSaleResponse> toOfferedForSaleResponses(List<DeviceOfferedForSaleItem> items);

	default DeviceToFinishResponse toToFinishResponse(DeviceToFinishItem item) {
		if (item == null) {
			return null;
		}

		return DeviceToFinishResponse.builder()
			.deviceId(item.getDeviceId())
			.status(toStatusResponse(item.getStatus()))
			.statusDate(item.getStatusDate())
			.model(toNamedIdResponse(item.getModel()))
			.appleSilicon(toNamedIdResponse(item.getAppleSilicon()))
			.unifiedMemory(toNamedIdResponse(item.getUnifiedMemory()))
			.storage(toNamedIdResponse(item.getStorage()))
			.build();
	}

	default List<DeviceToFinishResponse> toToFinishResponses(List<DeviceToFinishItem> items) {
		return items.stream()
			.map(this::toToFinishResponse)
			.toList();
	}

	default DeviceToFinishResponse.DeviceStatusResponse toStatusResponse(DeviceToFinishItem.Status status) {
		if (status == null) {
			return null;
		}

		DeviceToFinishItem.StatusClassification classification = status.getClassification();

		return DeviceToFinishResponse.DeviceStatusResponse.builder()
			.id(status.getId())
			.name(status.getName())
			.isEndstatus(status.getEndstatus())
			.sortOrder(status.getSortOrder())
			.deviceStatusClassification(classification == null ? null :
				DeviceToFinishResponse.DeviceStatusClassificationResponse.builder()
					.id(classification.getId())
					.name(classification.getName())
					.build())
			.build();
	}
}