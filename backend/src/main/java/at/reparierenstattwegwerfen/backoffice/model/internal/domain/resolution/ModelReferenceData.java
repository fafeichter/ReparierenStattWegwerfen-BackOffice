package at.reparierenstattwegwerfen.backoffice.model.internal.domain.resolution;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
public record ModelReferenceData(List<Device> devices) {

	/**
	 * An id together with its human-readable name (silicon, color, storage or unified memory).
	 */
	public record Reference(Integer id, String name) {
	}

	public record Device(
		Integer id,
		String model,
		String name,
		Year releaseYear,
		BigDecimal screenSizeInch,
		List<Reference> silicons,
		List<Reference> colors,
		List<Reference> storages,
		List<Reference> unifiedMemories
	) {
	}
}