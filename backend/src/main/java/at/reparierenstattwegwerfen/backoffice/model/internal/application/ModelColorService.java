package at.reparierenstattwegwerfen.backoffice.model.internal.application;

import at.reparierenstattwegwerfen.backoffice.model.ModelColorDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelColorUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 09.07.2026
 */
@Service
@RequiredArgsConstructor
public class ModelColorService implements ModelColorUseCase, ModelColorDetailsService {

	private final ModelColorRepository modelColorRepository;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getColorsForModel(Integer modelId) {
		return modelColorRepository.getColorsForModel(modelId)
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getColor(Integer modelColorId) {
		return NamedIdRef.from(modelColorRepository.getColorById(modelColorId));
	}
}