package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivitySummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceLastActivitySummary;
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

	DeviceActivityResponse toResponse(DeviceActivitySummary item);

	List<DeviceActivityResponse> toResponses(List<DeviceActivitySummary> items);

	DeviceLastActivityResponse toLastActivityResponse(DeviceLastActivitySummary item);

	List<DeviceLastActivityResponse> toLastActivityResponses(List<DeviceLastActivitySummary> items);
}