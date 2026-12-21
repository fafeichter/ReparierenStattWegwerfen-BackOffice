package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeature;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSilicon;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAvailableAppleSilicon;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColor;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class ModelPersistenceMapperTests {

	private final ModelPersistenceMapper mapper = new ModelPersistenceMapperImpl();

	private static ModelAppleSiliconEntity siliconEntity(int id, String name, int sortOrder) {
		ModelAppleSiliconGenerationEntity generation = new ModelAppleSiliconGenerationEntity();
		generation.setId(1);
		generation.setName("M3");
		generation.setSortOrder(3);

		ModelAppleSiliconVariantEntity variant = new ModelAppleSiliconVariantEntity();
		variant.setId(2);
		variant.setName("Pro");
		variant.setGeneration(generation);
		variant.setSortOrder(2);

		ModelAppleSiliconEntity silicon = new ModelAppleSiliconEntity();
		silicon.setId(id);
		silicon.setName(name);
		silicon.setVariant(variant);
		silicon.setNumberCpuEfficiencyCores(6);
		silicon.setNumberCpuPerformanceCores(6);
		silicon.setNumberCpuSuperCores(0);
		silicon.setNumberGpuCores(18);
		silicon.setSortOrder(sortOrder);
		return silicon;
	}

	private static ModelStorageEntity storageEntity() {
		ModelStorageEntity storage = new ModelStorageEntity();
		storage.setId(1);
		storage.setSize((short) 512);
		storage.setUnit(DataUnit.GIGABYTES);
		storage.setSortOrder(1);
		return storage;
	}

	private static ModelAppleSiliconUnifiedMemoryEntity memoryEntity() {
		ModelAppleSiliconUnifiedMemoryEntity memory = new ModelAppleSiliconUnifiedMemoryEntity();
		memory.setId(1);
		memory.setSize((short) 18);
		memory.setUnit(DataUnit.GIGABYTES);
		memory.setSortOrder(1);
		return memory;
	}

	private static ModelAvailableAppleSiliconEntity availableSiliconEntity(int id, String name, int sortOrder) {
		ModelAvailableAppleSiliconEntity available = new ModelAvailableAppleSiliconEntity();
		available.setId(id);
		available.setModelAppleSilicon(siliconEntity(id, name, sortOrder));
		available.setAvailableStorages(new LinkedHashSet<>(List.of(storageEntity())));
		available.setAvailableUnifiedMemories(new LinkedHashSet<>(List.of(memoryEntity())));
		return available;
	}

	@Test
	void mapsTheModelWithItsSeries() {
		ModelSeriesEntity series = new ModelSeriesEntity();
		series.setId(1);
		series.setCode(ModelSeriesCode.MACBOOK_PRO);
		series.setName("MacBook Pro");
		series.setSortOrder(1);
		ModelEntity entity = new ModelEntity();
		entity.setId(4);
		entity.setName("MacBook Pro 14 (2023)");
		entity.setModelSeries(series);
		entity.setModelNumber("A2918");
		entity.setTechnicalSpecsUrl("https://support.apple.com/specs");
		entity.setReleaseYear((short) 2023);
		entity.setReleaseMonth((short) 11);
		entity.setDisplaySize((short) 14);
		entity.setDisplaySizeExact(new BigDecimal("14.2"));

		Model model = mapper.toDomain(entity);

		assertThat(model.getId()).isEqualTo(4);
		assertThat(model.getName()).isEqualTo("MacBook Pro 14 (2023)");
		assertThat(model.getModelSeries().getCode()).isEqualTo(ModelSeriesCode.MACBOOK_PRO);
		assertThat(model.getModelSeries().getName()).isEqualTo("MacBook Pro");
		assertThat(model.getModelNumber()).isEqualTo("A2918");
		assertThat(model.getTechnicalSpecsUrl()).isEqualTo("https://support.apple.com/specs");
		assertThat(model.getReleaseDate()).hasToString("2023-11");
		assertThat(model.getDisplaySize()).isEqualTo((short) 14);
		assertThat(model.getDisplaySizeExact()).isEqualByComparingTo("14.2");
	}

	@Test
	void mapsAFeatureTogetherWithItsCategory() {
		ModelFeatureCategoryEntity category = new ModelFeatureCategoryEntity();
		category.setId(1);
		category.setValue("Display");
		category.setSortOrder(1);
		ModelFeatureEntity entity = new ModelFeatureEntity();
		entity.setId(2);
		entity.setName("Retina");
		entity.setModelFeatureCategory(category);
		entity.setSortOrder(1);

		ModelFeature feature = mapper.toDomain(entity);

		assertThat(feature.getName()).isEqualTo("Retina");
		assertThat(feature.getCategoryName()).isEqualTo("Display");
	}

	@Test
	void mapsAColor() {
		ModelColorEntity entity = new ModelColorEntity();
		entity.setId(3);
		entity.setName("Space Black");
		entity.setSortOrder(1);

		ModelColor color = mapper.toDomain(entity);

		assertThat(color.getId()).isEqualTo(3);
		assertThat(color.getName()).isEqualTo("Space Black");
	}

	@Test
	void mapsASiliconWithVariantAndGeneration() {
		ModelAppleSilicon silicon = mapper.toDomain(siliconEntity(5, "M3 Pro", 1));

		assertThat(silicon.getName()).isEqualTo("M3 Pro");
		assertThat(silicon.getVariant().getName()).isEqualTo("Pro");
		assertThat(silicon.getVariant().getGeneration().getName()).isEqualTo("M3");
		assertThat(silicon.getNumberCpuEfficiencyCores()).isEqualTo(6);
		assertThat(silicon.getNumberGpuCores()).isEqualTo(18);
	}

	@Test
	void availableSiliconsAreSortedBySiliconSortOrderAndKeepTheirOptions() {
		Set<ModelAvailableAppleSiliconEntity> entities = new LinkedHashSet<>();
		entities.add(availableSiliconEntity(2, "M3 Max", 30));
		entities.add(availableSiliconEntity(1, "M3 Pro", 20));
		entities.add(availableSiliconEntity(3, "M3", 10));

		List<ModelAvailableAppleSilicon> available = mapper.toDomain(entities);

		assertThat(available).extracting(entry -> entry.getModelAppleSilicon().getName())
			.containsExactly("M3", "M3 Pro", "M3 Max");
		assertThat(available.getFirst().getAvailableStorages()).singleElement()
			.satisfies(storage -> assertThat(storage.getName()).isEqualTo("512 GB"));
		assertThat(available.getFirst().getAvailableUnifiedMemories()).singleElement()
			.satisfies(memory -> assertThat(memory.getName()).isEqualTo("18 GB"));
	}

	@Test
	void noAvailableSiliconsMeansAnEmptyList() {
		assertThat(mapper.toDomain(Set.<ModelAvailableAppleSiliconEntity>of())).isEmpty();
	}

	@Test
	void nullEntitiesAreMappedToNull() {
		assertThat(mapper.toDomain((ModelEntity) null)).isNull();
		assertThat(mapper.toDomain((ModelFeatureEntity) null)).isNull();
		assertThat(mapper.toDomain((ModelColorEntity) null)).isNull();
		assertThat(mapper.toDomain((ModelAppleSiliconEntity) null)).isNull();
	}
}