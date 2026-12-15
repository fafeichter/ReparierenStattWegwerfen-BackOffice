package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade.DeviceGradeItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.notes.DeviceNoteItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts.DeviceSparePartItem;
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

	DeviceGradeResponse toGradeResponse(DeviceGradeItem item);

	List<DeviceGradeResponse> toGradeResponses(List<DeviceGradeItem> items);

	DeviceNoteResponse toNoteResponse(DeviceNoteItem item);

	List<DeviceNoteResponse> toNoteResponses(List<DeviceNoteItem> items);

	DeviceSparePartResponse toSparePartResponse(DeviceSparePartItem item);

	List<DeviceSparePartResponse> toSparePartResponses(List<DeviceSparePartItem> items);
}