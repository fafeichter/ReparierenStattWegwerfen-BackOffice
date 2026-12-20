package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.FailedAsyncEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Service
@RequiredArgsConstructor
public class FailedAsyncEventService implements FailedAsyncEventUseCase {

	private final FailedAsyncEventRepository failedAsyncEventRepository;
	private final FailedAsyncEventDetailsMapper mapper;

	@Override
	public List<FailedAsyncEventDetails> getFailedAsyncEvents() {
		return mapper.toDetails(failedAsyncEventRepository.findAll());
	}
}