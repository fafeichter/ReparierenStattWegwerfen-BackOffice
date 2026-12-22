package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelReferenceDataTests {

	@Test
	void convertsTheIdNameMapsOfTheJsonFormatToReferenceLists() {
		ModelReferenceData data = ModelReferenceData.fromJson(
			new TreeMap<>(Map.of(1, "M1", 2, "M2")),
			new TreeMap<>(Map.of(3, "256 GB")),
			new TreeMap<>(Map.of(4, "16 GB")),
			new TreeMap<>(Map.of(5, "Silver")),
			List.of());

		assertThat(data.silicons()).containsExactly(
			new ModelReferenceData.Silicon(1, "M1"), new ModelReferenceData.Silicon(2, "M2"));
		assertThat(data.storages()).containsExactly(new ModelReferenceData.Storage(3, "256 GB"));
		assertThat(data.unifiedMemories()).containsExactly(new ModelReferenceData.Memory(4, "16 GB"));
		assertThat(data.colors()).containsExactly(new ModelReferenceData.Color(5, "Silver"));
		assertThat(data.models()).isEmpty();
	}
}