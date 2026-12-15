package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics;
import at.reparierenstattwegwerfen.backoffice.model.ModelDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelDetailDto;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelDto;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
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
public class ModelService implements ModelDetailsService {

	private final ModelRepository modelRepository;
	private final ModelStorageRepository modelStorageRepository;
	private final ModelColorRepository modelColorRepository;
	private final ModelAppleSiliconUnifiedMemoryRepository modelAppleSiliconUnifiedMemoryRepository;
	private final ModelAppleSiliconRepository modelAppleSiliconRepository;
	private final ModelFeatureRepository modelFeatureRepository;

	@Transactional(readOnly = true)
	@Override
	public NamedIdDto getModel(Integer modelId) {
		return NamedIdDto.from(modelRepository.getModelById(modelId));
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
	public NamedIdDto getModelSeries(Integer modelId) {
		return NamedIdDto.from(modelRepository.getModelSeriesByModelId(modelId));
	}

	@Transactional(readOnly = true)
	public List<ModelDto> getAllMacBooks() {
		return toModelDtos(modelRepository.findAllMacBooks());
	}

	@Transactional(readOnly = true)
	public List<ModelDto> getAllIPads() {
		return toModelDtos(modelRepository.findAllIPads());
	}

	private List<ModelDto> toModelDtos(List<Model> models) {
		return models.stream()
			.map(model -> ModelDto.builder()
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
	public ModelDetailDto getModelDetails(Integer modelId) {
		Model model = modelRepository.getModelById(modelId);
		List<ModelAppleSilicon> availableAppleSilicons = modelAppleSiliconRepository.getAppleSiliconsForModel(modelId);
		List<ModelColor> availableColors = modelColorRepository.getColorsForModel(modelId);
		List<ModelFeature> availableFeatures = modelFeatureRepository.getFeaturesForModel(modelId);

		return ModelDetailDto.builder()
			.id(model.getId())
			.name(model.getName())
			.series(model.getModelSeries().getName())
			.modelNumber(model.getModelNumber())
			.technicalSpecsUrl(model.getTechnicalSpecsUrl())
			.releaseDate(YearMonth.of(model.getReleaseYear(), model.getReleaseMonth()))
			.displaySize(model.getDisplaySize())
			.displaySizeExact(model.getDisplaySizeExact())
			.colors(availableColors.stream()
				.map(color -> ModelDetailDto.ColorDto.builder()
					.id(color.getId())
					.name(color.getName())
					.build())
				.toList())
			.features(availableFeatures.stream()
				.map(this::toFeatureDto)
				.toList())
			.siliconOptions(availableAppleSilicons.stream()
				.map(appleSilicon -> toSiliconDto(modelId, appleSilicon.getId()))
				.toList())
			.build();
	}

	private ModelDetailDto.FeatureDto toFeatureDto(ModelFeature feature) {
		return ModelDetailDto.FeatureDto.builder()
			.id(feature.getId())
			.name(feature.getName())
			.category(feature.getModelFeatureCategory().getValue())
			.build();
	}

	private ModelDetailDto.SiliconDto toSiliconDto(Integer modelId, Integer appleSiliconId) {
		ModelAppleSilicon appleSilicon = modelAppleSiliconRepository.getAppleSiliconById(appleSiliconId);
		List<ModelStorage> availableStorages = modelStorageRepository
			.getStoragesForModelAndAppleSilicon(modelId, appleSiliconId);
		List<ModelAppleSiliconUnifiedMemory> availableUnifiedMemories = modelAppleSiliconUnifiedMemoryRepository
			.getUnifiedMemoriesForModelAndAppleSilicon(modelId, appleSiliconId);

		return ModelDetailDto.SiliconDto.builder()
			.id(appleSiliconId)
			.name(appleSilicon.getName())
			.variant(NamedIdDto.from(appleSilicon.getVariant()))
			.numberCpuEfficiencyCores(appleSilicon.getNumberCpuEfficiencyCores())
			.numberCpuPerformanceCores(appleSilicon.getNumberCpuPerformanceCores())
			.numberCpuSuperCores(appleSilicon.getNumberCpuSuperCores())
			.numberGpuCores(appleSilicon.getNumberGpuCores())
			.storageOptions(availableStorages.stream()
				.map(storage -> toSizeDto(storage.getId(), storage.getSize(), storage.getUnit()))
				.toList())
			.memoryOptions(availableUnifiedMemories.stream()
				.map(memory -> toSizeDto(memory.getId(), memory.getSize(), memory.getUnit()))
				.toList())
			.build();
	}

	private ModelDetailDto.SizeDto toSizeDto(Integer id, Short size, DataUnit unit) {
		return ModelDetailDto.SizeDto.builder()
			.id(id)
			.size(size)
			.unit(DataUnits.toSuffix(unit))
			.build();
	}
}