package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemory;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorage;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class ModelTests {

	@Test
	void releaseDateCombinesYearAndMonth() {
		Model model = Model.reconstitute().id(1).releaseYear((short) 2023).releaseMonth((short) 10).build();

		assertThat(model.getReleaseDate()).isEqualTo(YearMonth.of(2023, 10));
	}

	@Test
	void featureExposesCategoryName() {
		ModelFeature feature = ModelFeature.reconstitute()
			.id(1)
			.name("ProMotion")
			.modelFeatureCategory(ModelFeatureCategory.reconstitute().id(2).value("Display").build())
			.build();

		assertThat(feature.getCategoryName()).isEqualTo("Display");
	}

	@Test
	void storageAndMemoryNamesAreFormattedFromSizeAndUnit() {
		ModelStorage storage = ModelStorage.reconstitute().id(1).size((short) 512).unit(DataUnit.GIGABYTES).build();
		ModelAppleSiliconUnifiedMemory memory = ModelAppleSiliconUnifiedMemory.reconstitute()
			.id(2)
			.size((short) 1)
			.unit(DataUnit.TERABYTES)
			.build();

		assertThat(storage.getName()).isEqualTo("512 GB");
		assertThat(memory.getName()).isEqualTo("1 TB");
	}
}