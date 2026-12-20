package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventFailed;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.FailedAsyncEventResponse;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper.FailedAsyncEventRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Component
@RequiredArgsConstructor
public class FailedAsyncEventWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final FailedAsyncEventRestMapper mapper;

	// Deliberately a plain, synchronous @EventListener: an @ApplicationModuleListener would store this notification as
	// an event publication itself, which could fail and be abandoned again.
	@EventListener
	void on(AsyncEventFailed event) {
		FailedAsyncEventResponse failedAsyncEvent = mapper.toResponse(event);

		template.convertAndSend("/topic/system/events/failed", failedAsyncEvent);
	}
}