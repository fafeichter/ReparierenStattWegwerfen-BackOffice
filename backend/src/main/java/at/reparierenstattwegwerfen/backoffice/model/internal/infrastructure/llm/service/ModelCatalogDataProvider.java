package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.dto.ModelReferenceData;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding(ModelReferenceData.class)
public class ModelCatalogDataProvider {

	private final ModelRepository modelRepository;
	private final ModelStorageRepository modelStorageRepository;
	private final ModelColorRepository modelColorRepository;
	private final ModelAppleSiliconUnifiedMemoryRepository modelAppleSiliconUnifiedMemoryRepository;
	private final ModelAppleSiliconRepository modelAppleSiliconRepository;

	/**
	 * De-duplicates by id (Macbook and iPad lists can overlap), sorts by id and maps to the reference record.
	 */
	private static <T extends NamedId, R> List<R> toReferences(Stream<T> items, BiFunction<Integer, String, R> factory) {
		Collection<T> distinct = items.collect(Collectors.toMap(
			NamedId::getId,
			Function.identity(),
			(first, second) -> first,
			TreeMap::new
		)).values();

		return distinct.stream()
			.map(item -> factory.apply(item.getId(), item.getName()))
			.toList();
	}

	/**
	 * Only invokes the suppliers that are needed for the given type, so no unnecessary queries are executed.
	 */
	private <T> Stream<T> select(ModelType modelType, Supplier<List<T>> forMacBooks, Supplier<List<T>> forIPads) {
		return switch (modelType) {
			case MACBOOK -> forMacBooks.get().stream();
			case IPAD -> forIPads.get().stream();
			case ALL -> Stream.concat(forMacBooks.get().stream(), forIPads.get().stream());
		};
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	public ModelReferenceData getModelReferenceData(ModelType modelType) {
		List<ModelReferenceData.Storage> storages = toReferences(
			select(modelType, modelStorageRepository::findForMacBooks, modelStorageRepository::findForIPads),
			ModelReferenceData.Storage::new
		);

		List<ModelReferenceData.Memory> unifiedMemories = toReferences(
			select(
				modelType,
				modelAppleSiliconUnifiedMemoryRepository::findForMacBooks,
				modelAppleSiliconUnifiedMemoryRepository::findForIPads
			),
			ModelReferenceData.Memory::new
		);

		List<ModelReferenceData.Silicon> silicons = toReferences(
			select(modelType,
				modelAppleSiliconRepository::findForMacBooks,
				modelAppleSiliconRepository::findForIPads),
			ModelReferenceData.Silicon::new
		);

		List<ModelReferenceData.Color> colors = toReferences(
			select(modelType, modelColorRepository::findForMacBooks, modelColorRepository::findForIPads),
			ModelReferenceData.Color::new
		);

		List<Model> catalogModels = select(modelType, modelRepository::findAllMacBooks, modelRepository::findAllIPads)
			.toList();
		List<ModelReferenceData.Model> models = toModelReferences(catalogModels);

		return new ModelReferenceData(silicons, storages, unifiedMemories, colors, models);
	}

	private List<ModelReferenceData.Model> toModelReferences(List<Model> models) {
		List<Integer> modelIds = models.stream().map(Model::getId).distinct().toList();
		Map<Integer, List<Integer>> siliconIds = modelAppleSiliconRepository.findIdsByModels(modelIds);
		Map<Integer, List<Integer>> colorIds = modelColorRepository.findIdsByModels(modelIds);
		Map<Integer, List<Integer>> storageIds = modelStorageRepository.findIdsByModels(modelIds);
		Map<Integer, List<Integer>> unifiedMemoryIds = modelAppleSiliconUnifiedMemoryRepository.findIdsByModels(modelIds);

		return models.stream()
			.map(model -> new ModelReferenceData.Model(
				model.getId(),
				model.getModelNumber(),
				model.getName(),
				YearMonth.of(model.getReleaseYear(), model.getReleaseMonth()),
				model.getDisplaySizeExact(),
				siliconIds.getOrDefault(model.getId(), List.of()),
				colorIds.getOrDefault(model.getId(), List.of()),
				storageIds.getOrDefault(model.getId(), List.of()),
				unifiedMemoryIds.getOrDefault(model.getId(), List.of())))
			.toList();
	}


	public enum ModelType {
		MACBOOK,
		IPAD,
		ALL
	}
}