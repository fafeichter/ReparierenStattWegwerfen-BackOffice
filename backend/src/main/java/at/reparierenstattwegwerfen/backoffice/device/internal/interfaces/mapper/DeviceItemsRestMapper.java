package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade.DeviceGradeSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.notes.DeviceNoteSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts.DeviceSparePartSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceGradeResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceNoteResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSparePartResponse;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface DeviceItemsRestMapper {

	DeviceGradeResponse toGradeResponse(DeviceGradeSummary item);

	List<DeviceGradeResponse> toGradeResponses(List<DeviceGradeSummary> items);

	DeviceNoteResponse toNoteResponse(DeviceNoteSummary item);

	List<DeviceNoteResponse> toNoteResponses(List<DeviceNoteSummary> items);

	DeviceSparePartResponse toSparePartResponse(DeviceSparePartSummary item);

	List<DeviceSparePartResponse> toSparePartResponses(List<DeviceSparePartSummary> items);
}