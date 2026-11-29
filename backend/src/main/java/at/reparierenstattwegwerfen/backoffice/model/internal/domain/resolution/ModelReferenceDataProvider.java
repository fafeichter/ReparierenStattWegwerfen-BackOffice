package at.reparierenstattwegwerfen.backoffice.model.internal.domain.resolution;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAvailableAppleSilicon;
import at.reparierenstattwegwerfen.backoffice.shared.NamedId;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding(ModelReferenceData.class)
public class ModelReferenceDataProvider {

	private final ModelRepository modelRepository;

	private static ModelReferenceData.Device toDevice(Model model) {
		List<ModelAvailableAppleSilicon> silicons = model.getAvailableAppleSilicons();

		return new ModelReferenceData.Device(
			model.getId(),
			model.getModelNumber(),
			model.getName(),
			YearMonth.of(model.getReleaseYear(), model.getReleaseMonth()),
			model.getDisplaySizeExact(),
			ids(silicons.stream().map(ModelAvailableAppleSilicon::getModelAppleSilicon)),
			ids(model.getAvailableColors().stream()),
			ids(silicons.stream().flatMap(silicon -> silicon.getAvailableStorages().stream())),
			ids(silicons.stream().flatMap(silicon -> silicon.getAvailableUnifiedMemories().stream()))
		);
	}

	/**
	 * Distinct (by id) id/name references, in order of first occurrence.
	 */
	private static <T extends NamedId, R> List<R> toReferences(Stream<T> elements, BiFunction<Integer, String, R> factory) {
		Map<Integer, String> namesById = new LinkedHashMap<>();

		elements.forEach(element -> namesById.putIfAbsent(element.getId(), element.getName()));

		return namesById.entrySet()
			.stream()
			.map(entry -> factory.apply(entry.getKey(), entry.getValue()))
			.toList();
	}

	private static List<Integer> ids(Stream<? extends NamedId> elements) {
		return elements.map(NamedId::getId)
			.distinct()
			.toList();
	}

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

		List<ModelAvailableAppleSilicon> availableAppleSilicons = models.stream()
			.flatMap(model -> model.getAvailableAppleSilicons().stream())
			.toList();

		return new ModelReferenceData(
			toReferences(availableAppleSilicons.stream().map(ModelAvailableAppleSilicon::getModelAppleSilicon), ModelReferenceData.Silicon::new),
			toReferences(availableAppleSilicons.stream().flatMap(silicon -> silicon.getAvailableStorages().stream()), ModelReferenceData.Storage::new),
			toReferences(availableAppleSilicons.stream().flatMap(silicon -> silicon.getAvailableUnifiedMemories().stream()), ModelReferenceData.Memory::new),
			toReferences(models.stream().flatMap(model -> model.getAvailableColors().stream()), ModelReferenceData.Color::new),
			models.stream().map(ModelReferenceDataProvider::toDevice).toList()
		);
	}

	public enum ModelType {
		MACBOOK,
		IPAD,
		ALL
	}
}