package at.reparierenstattwegwerfen.backoffice.model.internal.application.model;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.*;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class ModelServiceTests {

	private final ModelRepository modelRepository = mock(ModelRepository.class);
	private final ModelStorageRepository storageRepository = mock(ModelStorageRepository.class);
	private final ModelColorRepository colorRepository = mock(ModelColorRepository.class);
	private final ModelAppleSiliconUnifiedMemoryRepository memoryRepository =
		mock(ModelAppleSiliconUnifiedMemoryRepository.class);
	private final ModelAppleSiliconRepository siliconRepository = mock(ModelAppleSiliconRepository.class);
	private final ModelFeatureRepository featureRepository = mock(ModelFeatureRepository.class);
	private final ModelService service = new ModelService(modelRepository, storageRepository, colorRepository,
		memoryRepository, siliconRepository, featureRepository);

	private static Model model() {
		return Model.reconstitute()
			.id(2)
			.name("MacBook Pro 14 (2023)")
			.modelSeries(ModelSeries.reconstitute().id(1).code(ModelSeriesCode.MACBOOK_PRO).name("MacBook Pro").build())
			.modelNumber("A2918")
			.technicalSpecsUrl("https://support.apple.com/specs")
			.releaseYear((short) 2023)
			.releaseMonth((short) 11)
			.displaySize((short) 14)
			.displaySizeExact(new BigDecimal("14.2"))
			.build();
	}

	@Test
	void resolvesTheModelAsNamedReference() {
		when(modelRepository.getById(2)).thenReturn(model());

		assertThat(service.getModel(ModelId.of(2))).isEqualTo(new NamedIdRef(2, "MacBook Pro 14 (2023)"));
	}

	@Test
	void resolvesTheSpecsUrlAndTheModelNumber() {
		when(modelRepository.getTechnicalSpecsUrl(2)).thenReturn("https://support.apple.com/specs");
		when(modelRepository.getModelNumber(2)).thenReturn("A2918");

		assertThat(service.getTechnicalSpecsUrl(ModelId.of(2))).isEqualTo("https://support.apple.com/specs");
		assertThat(service.getModelNumber(ModelId.of(2))).isEqualTo("A2918");
	}

	@Test
	void resolvesTheSeriesOfTheModel() {
		when(modelRepository.getSeries(2))
			.thenReturn(ModelSeries.reconstitute().id(1).code(ModelSeriesCode.MACBOOK_PRO).name("MacBook Pro").build());

		assertThat(service.getModelSeries(ModelId.of(2))).isEqualTo(new NamedIdRef(1, "MacBook Pro"));
	}

	@Test
	void listsMacBooksAndIPadsAsSummaries() {
		when(modelRepository.findAllMacBooks()).thenReturn(List.of(model()));
		when(modelRepository.findAllIPads()).thenReturn(List.of());

		assertThat(service.getAllMacBooks()).singleElement().satisfies(summary -> {
			assertThat(summary.getId()).isEqualTo(2);
			assertThat(summary.getName()).isEqualTo("MacBook Pro 14 (2023)");
			assertThat(summary.getModelNumber()).isEqualTo("A2918");
			assertThat(summary.getReleaseYear()).isEqualTo((short) 2023);
			assertThat(summary.getReleaseMonth()).isEqualTo((short) 11);
		});
		assertThat(service.getAllIPads()).isEmpty();
	}

	@Test
	void assemblesTheModelDetailsWithColorsFeaturesAndSiliconOptions() {
		when(modelRepository.getById(2)).thenReturn(model());
		when(colorRepository.findByModel(2))
			.thenReturn(List.of(ModelColor.reconstitute().id(3).name("Space Black").build()));
		when(featureRepository.findByModel(2)).thenReturn(List.of(ModelFeature.reconstitute()
			.id(4)
			.name("Retina")
			.modelFeatureCategory(ModelFeatureCategory.reconstitute().id(1).value("Display").build())
			.build()));
		ModelAppleSilicon silicon = ModelAppleSilicon.reconstitute()
			.id(5)
			.name("M3 Pro")
			.variant(ModelAppleSiliconVariant.reconstitute().id(6).name("Pro").build())
			.numberCpuEfficiencyCores(6)
			.numberCpuPerformanceCores(6)
			.numberCpuSuperCores(0)
			.numberGpuCores(18)
			.build();
		when(siliconRepository.findByModel(2)).thenReturn(List.of(silicon));
		when(siliconRepository.getById(5)).thenReturn(silicon);
		when(storageRepository.findByModelAndAppleSilicon(2, 5)).thenReturn(List.of(
			ModelStorage.reconstitute().id(7).size((short) 512).unit(DataUnit.GIGABYTES).build()));
		when(memoryRepository.findByModelAndAppleSilicon(2, 5)).thenReturn(List.of(
			ModelAppleSiliconUnifiedMemory.reconstitute().id(8).size((short) 18).unit(DataUnit.GIGABYTES).build()));

		ModelDetails details = service.getModelDetails(2);

		assertThat(details.getId()).isEqualTo(2);
		assertThat(details.getName()).isEqualTo("MacBook Pro 14 (2023)");
		assertThat(details.getSeries()).isEqualTo("MacBook Pro");
		assertThat(details.getModelNumber()).isEqualTo("A2918");
		assertThat(details.getTechnicalSpecsUrl()).isEqualTo("https://support.apple.com/specs");
		assertThat(details.getReleaseDate()).isEqualTo(YearMonth.of(2023, 11));
		assertThat(details.getDisplaySize()).isEqualTo((short) 14);
		assertThat(details.getDisplaySizeExact()).isEqualByComparingTo("14.2");
		assertThat(details.getColors()).containsExactly(ModelDetails.Color.builder().id(3).name("Space Black").build());
		assertThat(details.getFeatures()).containsExactly(
			ModelDetails.Feature.builder().id(4).name("Retina").category("Display").build());
		assertThat(details.getSiliconOptions()).containsExactly(ModelDetails.Silicon.builder()
			.id(5)
			.name("M3 Pro")
			.variant(new NamedIdRef(6, "Pro"))
			.numberCpuEfficiencyCores(6)
			.numberCpuPerformanceCores(6)
			.numberCpuSuperCores(0)
			.numberGpuCores(18)
			.storageOptions(List.of(ModelDetails.Size.builder().id(7).size((short) 512).unit("GB").build()))
			.memoryOptions(List.of(ModelDetails.Size.builder().id(8).size((short) 18).unit("GB").build()))
			.build());
	}
}