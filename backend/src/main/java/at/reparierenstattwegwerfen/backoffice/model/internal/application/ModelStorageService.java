package at.reparierenstattwegwerfen.backoffice.model.internal.application;

import at.reparierenstattwegwerfen.backoffice.model.ModelStorageApi;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelStorageUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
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
public class ModelStorageService implements ModelStorageUseCase, ModelStorageApi {

	private final ModelStorageRepository modelStorageRepository;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getStoragesForModelAndAppleSilicon(Integer modelId, Integer appleSiliconId) {
		return modelStorageRepository.findByModelAndAppleSilicon(modelId, appleSiliconId)
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getStorage(Integer modelStorageId) {
		return NamedIdRef.from(modelStorageRepository.getById(modelStorageId));
	}
}