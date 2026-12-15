package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.model.ModelReferenceData;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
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

	private static List<Integer> ids(List<? extends NamedId> items) {
		return items.stream()
			.map(NamedId::getId)
			.distinct()
			.toList();
	}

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
			select(modelType, modelStorageRepository::getStoragesForMacBooks, modelStorageRepository::getStoragesForIPads),
			ModelReferenceData.Storage::new
		);

		List<ModelReferenceData.Memory> unifiedMemories = toReferences(
			select(
				modelType,
				modelAppleSiliconUnifiedMemoryRepository::getUnifiedMemoriesForMacBooks,
				modelAppleSiliconUnifiedMemoryRepository::getUnifiedMemoriesForIPads
			),
			ModelReferenceData.Memory::new
		);

		List<ModelReferenceData.Silicon> silicons = toReferences(
			select(modelType,
				modelAppleSiliconRepository::getAppleSiliconsForMacBooks,
				modelAppleSiliconRepository::getAppleSiliconsForIPads),
			ModelReferenceData.Silicon::new
		);

		List<ModelReferenceData.Color> colors = toReferences(
			select(modelType, modelColorRepository::getColorsForMacBooks, modelColorRepository::getColorsForIPads),
			ModelReferenceData.Color::new
		);

		List<ModelReferenceData.Model> models = select(modelType, modelRepository::findAllMacBooks,
			modelRepository::findAllIPads)
			.map(this::provide)
			.toList();

		return new ModelReferenceData(silicons, storages, unifiedMemories, colors, models);
	}

	private ModelReferenceData.Model provide(Model model) {
		Integer modelId = model.getId();
		List<ModelAppleSilicon> appleSiliconsForModel = modelAppleSiliconRepository.getAppleSiliconsForModel(modelId);
		List<ModelStorage> storagesForModel = modelStorageRepository.getStoragesForModel(modelId);
		List<ModelColor> colorsForModel = modelColorRepository.getColorsForModel(modelId);
		List<ModelAppleSiliconUnifiedMemory> unifiedMemoriesForModel = modelAppleSiliconUnifiedMemoryRepository.getUnifiedMemoriesForModel(modelId);

		return new ModelReferenceData.Model(
			modelId,
			model.getModelNumber(),
			model.getName(),
			YearMonth.of(model.getReleaseYear(), model.getReleaseMonth()),
			model.getDisplaySizeExact(),
			ids(appleSiliconsForModel),
			ids(colorsForModel),
			ids(storagesForModel),
			ids(unifiedMemoriesForModel)
		);
	}


	public enum ModelType {
		MACBOOK,
		IPAD,
		ALL
	}
}