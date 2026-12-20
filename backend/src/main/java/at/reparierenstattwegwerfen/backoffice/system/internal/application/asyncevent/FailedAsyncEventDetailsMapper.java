package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.FailedAsyncEvent;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Mapper
public interface FailedAsyncEventDetailsMapper {

	FailedAsyncEventDetails toDetails(FailedAsyncEvent failedAsyncEvent);

	List<FailedAsyncEventDetails> toDetails(List<FailedAsyncEvent> failedAsyncEvents);
}