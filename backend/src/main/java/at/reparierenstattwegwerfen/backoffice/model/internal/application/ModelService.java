package at.reparierenstattwegwerfen.backoffice.model.internal.application;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeatureRepository;
import at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelView;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelSummary;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeature;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 09.06.2026
 */
@Service
@RequiredArgsConstructor
public class ModelService implements ModelUseCase, ModelApi {

	private final ModelRepository modelRepository;
	private final ModelStorageRepository modelStorageRepository;
	private final ModelColorRepository modelColorRepository;
	private final ModelAppleSiliconUnifiedMemoryRepository modelAppleSiliconUnifiedMemoryRepository;
	private final ModelAppleSiliconRepository modelAppleSiliconRepository;
	private final ModelFeatureRepository modelFeatureRepository;

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getModel(Integer modelId) {
		return NamedIdRef.from(modelRepository.getById(modelId));
	}

	@Transactional(readOnly = true)
	@Override
	public String getTechnicalSpecsUrl(Integer modelId) {
		return modelRepository.getTechnicalSpecsUrl(modelId);
	}

	@Transactional(readOnly = true)
	@Override
	public String getModelNumber(Integer modelId) {
		return modelRepository.getModelNumber(modelId);
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getModelSeries(Integer modelId) {
		return NamedIdRef.from(modelRepository.getSeries(modelId));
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
	public ModelView getModelDetails(Integer modelId) {
		Model model = modelRepository.getById(modelId);
		List<ModelAppleSilicon> availableAppleSilicons = modelAppleSiliconRepository.findByModel(modelId);
		List<ModelColor> availableColors = modelColorRepository.findByModel(modelId);
		List<ModelFeature> availableFeatures = modelFeatureRepository.findByModel(modelId);

		return ModelView.builder()
			.id(model.getId())
			.name(model.getName())
			.series(model.getModelSeries().getName())
			.modelNumber(model.getModelNumber())
			.technicalSpecsUrl(model.getTechnicalSpecsUrl())
			.releaseDate(model.getReleaseDate())
			.displaySize(model.getDisplaySize())
			.displaySizeExact(model.getDisplaySizeExact())
			.colors(availableColors.stream()
				.map(color -> ModelView.Color.builder().id(color.getId()).name(color.getName()).build())
				.toList())
			.features(availableFeatures.stream()
				.map(this::toFeature)
				.toList())
			.siliconOptions(availableAppleSilicons.stream()
				.map(appleSilicon -> toSilicon(modelId, appleSilicon.getId()))
				.toList())
			.build();
	}

	private ModelView.Feature toFeature(ModelFeature feature) {
		return ModelView.Feature.builder()
			.id(feature.getId())
			.name(feature.getName())
			.category(feature.getCategoryName())
			.build();
	}

	private ModelView.Silicon toSilicon(Integer modelId, Integer appleSiliconId) {
		ModelAppleSilicon appleSilicon = modelAppleSiliconRepository.getById(appleSiliconId);
		List<ModelStorage> availableStorages = modelStorageRepository
			.findByModelAndAppleSilicon(modelId, appleSiliconId);
		List<ModelAppleSiliconUnifiedMemory> availableUnifiedMemories = modelAppleSiliconUnifiedMemoryRepository
			.findByModelAndAppleSilicon(modelId, appleSiliconId);

		return ModelView.Silicon.builder()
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

	private ModelView.Size toSize(Integer id, Short size, DataUnit unit) {
		return ModelView.Size.builder().id(id).size(size).unit(unit.getSuffix()).build();
	}
}