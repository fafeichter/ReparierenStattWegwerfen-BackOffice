package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.model.ModelReferenceData;
import at.reparierenstattwegwerfen.backoffice.shared.NamedId;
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

	private static ModelReferenceData.Model provide(Model model) {
		List<ModelAvailableAppleSilicon> available = model.getAvailableAppleSilicons();

		return new ModelReferenceData.Model(
			model.getId(),
			model.getModelNumber(),
			model.getName(),
			YearMonth.of(model.getReleaseYear(), model.getReleaseMonth()),
			model.getDisplaySizeExact(),
			ids(available.stream().map(ModelAvailableAppleSilicon::getModelAppleSilicon)),
			ids(model.getAvailableColors().stream()),
			ids(available.stream().flatMap(entry -> entry.getAvailableStorages().stream())),
			ids(available.stream().flatMap(entry -> entry.getAvailableUnifiedMemories().stream()))
		);
	}

	/**
	 * Only invokes the suppliers that are needed for the given type, so no unnecessary queries are executed.
	 */
	private static <T> Stream<T> select(ModelType modelType, Supplier<List<T>> forMacbooks, Supplier<List<T>> forIPads) {
		return switch (modelType) {
			case MACBOOK -> forMacbooks.get().stream();
			case IPAD -> forIPads.get().stream();
			case ALL -> Stream.concat(forMacbooks.get().stream(), forIPads.get().stream());
		};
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

	private static List<Integer> ids(Stream<? extends NamedId> items) {
		return items.map(NamedId::getId)
			.distinct()
			.toList();
	}

	@Transactional(readOnly = true)
	public ModelReferenceData getModelReferenceData(ModelType modelType) {
		List<Model> models = switch (modelType) {
			case MACBOOK -> modelRepository.findAllMacBooksWithRelations();
			case IPAD -> modelRepository.findAllIPadsWithRelations();
			case ALL -> {
				List<Model> macbooks = modelRepository.findAllMacBooksWithRelations();
				List<Model> ipads = modelRepository.findAllIPadsWithRelations();

				yield Stream.concat(macbooks.stream(), ipads.stream())
					.toList();
			}
		};

		// Silicons are not loaded separately: only the ones actually offered by the selected models are relevant.
		List<ModelReferenceData.Silicon> silicons = toReferences(
			select(modelType,
				modelAppleSiliconRepository::getAppleSiliconsForMacbooks,
				modelAppleSiliconRepository::getAppleSiliconsForIPads),
			ModelReferenceData.Silicon::new
		);

		List<ModelReferenceData.Storage> storages = toReferences(
			select(modelType, modelStorageRepository::getStoragesForMacbooks, modelStorageRepository::getStoragesForIPads),
			ModelReferenceData.Storage::new
		);

		List<ModelReferenceData.Memory> unifiedMemories = toReferences(
			select(
				modelType,
				modelAppleSiliconUnifiedMemoryRepository::getUnifiedMemoriesForMacbooks,
				modelAppleSiliconUnifiedMemoryRepository::getUnifiedMemoriesForIPads
			),
			ModelReferenceData.Memory::new
		);

		List<ModelReferenceData.Color> colors = toReferences(
			select(modelType, modelColorRepository::getColorsForMacbooks, modelColorRepository::getColorsForIPads),
			ModelReferenceData.Color::new
		);

		List<ModelReferenceData.Model> devices = models.stream()
			.map(ModelCatalogDataProvider::provide)
			.toList();

		return new ModelReferenceData(silicons, storages, unifiedMemories, colors, devices);
	}

	public enum ModelType {
		MACBOOK,
		IPAD,
		ALL
	}
}