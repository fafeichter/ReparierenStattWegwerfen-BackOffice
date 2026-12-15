package at.reparierenstattwegwerfen.backoffice.model.internal.application;

import at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics;
import at.reparierenstattwegwerfen.backoffice.model.ModelDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelDetails;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelSummary;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeature;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.unit.DataUnit;

import java.time.YearMonth;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 09.06.2026
 */
@Service
@RequiredArgsConstructor
public class ModelService implements ModelUseCase, ModelDetailsService {

	private final ModelRepository modelRepository;
	private final ModelStorageRepository modelStorageRepository;
	private final ModelColorRepository modelColorRepository;
	private final ModelAppleSiliconUnifiedMemoryRepository modelAppleSiliconUnifiedMemoryRepository;
	private final ModelAppleSiliconRepository modelAppleSiliconRepository;
	private final ModelFeatureRepository modelFeatureRepository;

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getModel(Integer modelId) {
		return NamedIdRef.from(modelRepository.getModelById(modelId));
	}

	@Transactional(readOnly = true)
	@Override
	public String getTechnicalSpecsUrl(Integer modelId) {
		return modelRepository.getTechnicalSpecsUrlByModelId(modelId);
	}

	@Transactional(readOnly = true)
	@Override
	public String getModelNumber(Integer modelId) {
		return modelRepository.getModelNumberByModelId(modelId);
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getModelSeries(Integer modelId) {
		return NamedIdRef.from(modelRepository.getModelSeriesByModelId(modelId));
	}

	@Transactional(readOnly = true)
	@Override
	public List<ModelSummary> getAllMacBooks() {
		return toModelSummaries(modelRepository.findAllMacBooks());
	}

	@Transactional(readOnly = true)
	@Override
	public List<ModelSummary> getAllIPads() {
		return toModelSummaries(modelRepository.findAllIPads());
	}

	private List<ModelSummary> toModelSummaries(List<Model> models) {
		return models.stream()
			.map(model -> ModelSummary.builder()
				.id(model.getId())
				.name(model.getName())
				.modelNumber(model.getModelNumber())
				.releaseYear(model.getReleaseYear())
				.releaseMonth(model.getReleaseMonth())
				.build())
			.toList();
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public ModelDetails getModelDetails(Integer modelId) {
		Model model = modelRepository.getModelById(modelId);
		List<ModelAppleSilicon> availableAppleSilicons = modelAppleSiliconRepository.getAppleSiliconsForModel(modelId);
		List<ModelColor> availableColors = modelColorRepository.getColorsForModel(modelId);
		List<ModelFeature> availableFeatures = modelFeatureRepository.getFeaturesForModel(modelId);

		return ModelDetails.builder()
			.id(model.getId())
			.name(model.getName())
			.series(model.getModelSeries().getName())
			.modelNumber(model.getModelNumber())
			.technicalSpecsUrl(model.getTechnicalSpecsUrl())
			.releaseDate(YearMonth.of(model.getReleaseYear(), model.getReleaseMonth()))
			.displaySize(model.getDisplaySize())
			.displaySizeExact(model.getDisplaySizeExact())
			.colors(availableColors.stream()
				.map(color -> ModelDetails.Color.builder().id(color.getId()).name(color.getName()).build())
				.toList())
			.features(availableFeatures.stream()
				.map(this::toFeature)
				.toList())
			.siliconOptions(availableAppleSilicons.stream()
				.map(appleSilicon -> toSilicon(modelId, appleSilicon.getId()))
				.toList())
			.build();
	}

	private ModelDetails.Feature toFeature(ModelFeature feature) {
		return ModelDetails.Feature.builder()
			.id(feature.getId())
			.name(feature.getName())
			.category(feature.getModelFeatureCategory().getValue())
			.build();
	}

	private ModelDetails.Silicon toSilicon(Integer modelId, Integer appleSiliconId) {
		ModelAppleSilicon appleSilicon = modelAppleSiliconRepository.getAppleSiliconById(appleSiliconId);
		List<ModelStorage> availableStorages = modelStorageRepository
			.getStoragesForModelAndAppleSilicon(modelId, appleSiliconId);
		List<ModelAppleSiliconUnifiedMemory> availableUnifiedMemories = modelAppleSiliconUnifiedMemoryRepository
			.getUnifiedMemoriesForModelAndAppleSilicon(modelId, appleSiliconId);

		return ModelDetails.Silicon.builder()
			.id(appleSiliconId)
			.name(appleSilicon.getName())
			.variant(NamedIdRef.from(appleSilicon.getVariant()))
			.numberCpuEfficiencyCores(appleSilicon.getNumberCpuEfficiencyCores())
			.numberCpuPerformanceCores(appleSilicon.getNumberCpuPerformanceCores())
			.numberCpuSuperCores(appleSilicon.getNumberCpuSuperCores())
			.numberGpuCores(appleSilicon.getNumberGpuCores())
			.storageOptions(availableStorages.stream()
				.map(storage -> toSize(storage.getId(), storage.getSize(), storage.getUnit()))
				.toList())
			.memoryOptions(availableUnifiedMemories.stream()
				.map(memory -> toSize(memory.getId(), memory.getSize(), memory.getUnit()))
				.toList())
			.build();
	}

	private ModelDetails.Size toSize(Integer id, Short size, DataUnit unit) {
		return ModelDetails.Size.builder().id(id).size(size).unit(DataUnits.toSuffix(unit)).build();
	}
}