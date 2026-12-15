package at.reparierenstattwegwerfen.backoffice.model.internal.application;

import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelAppleSiliconUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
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
public class ModelAppleSiliconService implements ModelAppleSiliconUseCase, ModelAppleSiliconDetailsService {

	private final ModelAppleSiliconRepository modelAppleSiliconRepository;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getAllAppleSiliconsForModel(Integer modelId) {
		return modelAppleSiliconRepository.getAppleSiliconsForModel(modelId)
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getAppleSilicon(Integer modelAppleSiliconId) {
		return NamedIdRef.from(modelAppleSiliconRepository.getAppleSiliconById(modelAppleSiliconId));
	}
}