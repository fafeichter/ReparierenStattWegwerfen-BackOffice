package at.reparierenstattwegwerfen.backoffice.model.internal.domain.resolution;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAvailableAppleSilicon;
import at.reparierenstattwegwerfen.backoffice.shared.NamedId;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding({
	ModelReferenceData.class,
	ModelReferenceData.Device.class,
	ModelReferenceData.Reference.class
})
public class ModelReferenceDataProvider {

	private final ModelRepository modelRepository;

	private static ModelReferenceData.Device toDevice(Model model) {
		List<ModelAvailableAppleSilicon> silicons = model.getAvailableAppleSilicons();

		return new ModelReferenceData.Device(
			model.getId(),
			model.getModelNumber(),
			model.getName(),
			Year.of(model.getReleaseYear()),
			model.getDisplaySizeExact(),
			references(silicons.stream().map(ModelAvailableAppleSilicon::getModelAppleSilicon)),
			references(model.getAvailableColors().stream()),
			references(silicons.stream().flatMap(silicon -> silicon.getAvailableStorages().stream())),
			references(silicons.stream().flatMap(silicon -> silicon.getAvailableUnifiedMemories().stream()))
		);
	}

	/**
	 * Distinct (by id) id/name references, sorted by id ascending. The deterministic order keeps the serialized
	 * catalog byte-identical between calls, which is required for prompt caching.
	 */
	private static List<ModelReferenceData.Reference> references(Stream<? extends NamedId> elements) {
		Map<Integer, String> namesById = new TreeMap<>();

		elements.forEach(element -> namesById.putIfAbsent(element.getId(), element.getName()));

		return namesById.entrySet()
			.stream()
			.map(entry -> new ModelReferenceData.Reference(entry.getKey(), entry.getValue()))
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

		return new ModelReferenceData(
			models.stream()
				.map(ModelReferenceDataProvider::toDevice)
				.toList()
		);
	}

	public enum ModelType {
		MACBOOK,
		IPAD,
		ALL
	}
}