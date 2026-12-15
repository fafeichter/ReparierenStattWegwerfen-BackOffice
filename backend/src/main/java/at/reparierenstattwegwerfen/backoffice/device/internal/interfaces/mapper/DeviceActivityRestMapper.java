package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivityItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceLastActivityItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceActivityResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceLastActivityResponse;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface DeviceActivityRestMapper {

	DeviceActivityResponse toResponse(DeviceActivityItem item);

	List<DeviceActivityResponse> toResponses(List<DeviceActivityItem> items);

	DeviceLastActivityResponse toLastActivityResponse(DeviceLastActivityItem item);

	List<DeviceLastActivityResponse> toLastActivityResponses(List<DeviceLastActivityItem> items);
}