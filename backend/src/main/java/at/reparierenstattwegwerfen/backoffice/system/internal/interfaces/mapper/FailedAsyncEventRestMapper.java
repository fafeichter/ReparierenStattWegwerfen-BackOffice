package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent.FailedAsyncEventDetails;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventFailed;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.FailedAsyncEventResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Mapper
public interface FailedAsyncEventRestMapper {

	@Mapping(target = "eventClassType", source = "eventType")
	FailedAsyncEventResponse toResponse(FailedAsyncEventDetails failedAsyncEvent);

	List<FailedAsyncEventResponse> toResponses(List<FailedAsyncEventDetails> failedAsyncEvents);

	@Mapping(target = "eventClassType", source = "eventType")
	FailedAsyncEventResponse toResponse(AsyncEventFailed event);

	default LocalDateTime toLocalDateTime(Instant instant) {
		return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
	}
}