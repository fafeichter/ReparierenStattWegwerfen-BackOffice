package at.reparierenstattwegwerfen.backoffice.model.internal.domain.resolution;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
public record ModelReferenceData(
	List<Silicon> silicons,
	List<Storage> storages,
	List<Memory> unifiedMemories,
	List<Color> colors,
	List<Device> devices
) {

	@JsonCreator
	public static ModelReferenceData fromJson(
		@JsonProperty("silicons") Map<Integer, String> silicons,
		@JsonProperty("storages") Map<Integer, String> storages,
		@JsonProperty("unifiedMemories") Map<Integer, String> memories,
		@JsonProperty("availableColors") Map<Integer, String> colors,
		@JsonProperty("devices") List<Device> devices
	) {
		return new ModelReferenceData(
			toList(silicons, Silicon::new),
			toList(storages, Storage::new),
			toList(memories, Memory::new),
			toList(colors, Color::new),
			devices
		);
	}

	private static <T> List<T> toList(Map<Integer, String> map, BiFunction<Integer, String, T> factory) {
		return map.entrySet()
			.stream()
			.map(entry -> factory.apply(entry.getKey(), entry.getValue()))
			.toList();
	}

	public record Silicon(Integer id, String name) {
	}

	public record Storage(Integer id, String name) {
	}

	public record Memory(Integer id, String name) {
	}

	public record Color(Integer id, String name) {
	}

	public record Device(
		Integer id,
		String model,
		String name,
		YearMonth releaseDate,
		BigDecimal screenSizeInch,
		List<Integer> availableSilicons,
		List<Integer> availableColors,
		List<Integer> availableStorages,
		List<Integer> availableUnifiedMemories
	) {
	}
}