package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent.FailedAsyncEventUseCase;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.FailedAsyncEventResponse;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper.FailedAsyncEventRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@RestController
@RequestMapping("/api/system/events/failed")
@RequiredArgsConstructor
public class FailedAsyncEventController {

	private final FailedAsyncEventUseCase failedAsyncEventUseCase;
	private final FailedAsyncEventRestMapper mapper;

	@GetMapping
	public List<FailedAsyncEventResponse> getFailedAsyncEvents() {
		return mapper.toResponses(failedAsyncEventUseCase.getFailedAsyncEvents());
	}
}