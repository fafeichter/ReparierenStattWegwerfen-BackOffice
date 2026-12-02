package at.reparierenstattwegwerfen.backoffice.model.internal.domain.resolution;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.shared.NamedId;
import at.reparierenstattwegwerfen.backoffice.shared.NamedIdDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Service
@RequiredArgsConstructor
public class ModelResolutionService {

	private final ModelRepository modelRepository;
	private final ModelColorRepository modelColorRepository;
	private final ModelAppleSiliconRepository modelAppleSiliconRepository;
	private final ModelStorageRepository modelStorageRepository;
	private final ModelAppleSiliconUnifiedMemoryRepository memoryRepository;
	private final ModelMatchExtractor modelMatchExtractor;

	@Transactional(readOnly = true)
	public ResolvedModelMatch resolveModelDetailsFromAd(String adUrl) {
		ModelMatchResponse rawAiResponse = modelMatchExtractor.extractModelDetails(adUrl);
		return resolveToDomainResponse(rawAiResponse);
	}

	private ResolvedModelMatch resolveToDomainResponse(ModelMatchResponse aiResponse) {
		if (aiResponse == null) return null;

		return ResolvedModelMatch.builder()
			.model(resolveModel(aiResponse))
			.modelColor(resolveColor(aiResponse))
			.modelStorage(resolveStorage(aiResponse))
			.modelAppleSilicon(resolveSilicon(aiResponse))
			.modelAppleSiliconUnifiedMemory(resolveMemory(aiResponse))
			.batteryMaximumCapacity(aiResponse.batteryMaximumCapacity().orElse(null))
			.batteryCycleCount(aiResponse.batteryCycleCount().orElse(null))
			.reportedDefect(aiResponse.reportedDefect().orElse(null))
			.serialNumber(aiResponse.serialNumber().orElse(null))
			.confidence(aiResponse.confidence())
			.sellerFirstName(aiResponse.sellerFirstName().orElse(null))
			.sellerLastName(aiResponse.sellerLastName().orElse(null))
			.build();
	}

	private NamedIdDto resolveModel(ModelMatchResponse response) {
		NamedId model = modelRepository.findById(response.modelId()).orElse(null);
		return NamedIdDto.from(model);
	}

	private NamedIdDto resolveColor(ModelMatchResponse response) {
		NamedId color = response.modelColorId().flatMap(modelColorRepository::findById).orElse(null);
		return NamedIdDto.from(color);
	}

	private NamedIdDto resolveStorage(ModelMatchResponse response) {
		NamedId storage = response.modelStorageId().flatMap(modelStorageRepository::findById).orElse(null);
		return NamedIdDto.from(storage);
	}

	private NamedIdDto resolveSilicon(ModelMatchResponse response) {
		NamedId silicon = response.modelAppleSiliconId().flatMap(modelAppleSiliconRepository::findById).orElse(null);
		return NamedIdDto.from(silicon);
	}

	private NamedIdDto resolveMemory(ModelMatchResponse response) {
		NamedId memory = response.modelAppleSiliconUnifiedMemoryId().flatMap(memoryRepository::findById).orElse(null);
		return NamedIdDto.from(memory);
	}
}