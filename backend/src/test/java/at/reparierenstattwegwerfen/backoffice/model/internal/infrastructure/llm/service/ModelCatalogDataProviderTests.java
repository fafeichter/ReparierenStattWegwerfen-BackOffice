package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.dto.ModelReferenceData;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelCatalogDataProviderTests {

	private final ModelRepository modelRepository = mock(ModelRepository.class);
	private final ModelStorageRepository storageRepository = mock(ModelStorageRepository.class);
	private final ModelColorRepository colorRepository = mock(ModelColorRepository.class);
	private final ModelAppleSiliconUnifiedMemoryRepository memoryRepository =
		mock(ModelAppleSiliconUnifiedMemoryRepository.class);
	private final ModelAppleSiliconRepository siliconRepository = mock(ModelAppleSiliconRepository.class);
	private final ModelCatalogDataProvider provider = new ModelCatalogDataProvider(modelRepository,
		storageRepository, colorRepository, memoryRepository, siliconRepository);

	private static <T extends NamedId> T named(Class<T> type, int id, String name) {
		T item = mock(type);
		when(item.getId()).thenReturn(id);
		when(item.getName()).thenReturn(name);
		return item;
	}

	@Test
	void loadsOnlyTheMacBookDataForTheTypeMacBook() {
		ModelStorage storage = named(ModelStorage.class, 2, "512 GB");
		ModelColor color = named(ModelColor.class, 3, "Silver");
		ModelAppleSilicon silicon = named(ModelAppleSilicon.class, 4, "M3");
		ModelAppleSiliconUnifiedMemory memory = named(ModelAppleSiliconUnifiedMemory.class, 5, "16 GB");
		when(storageRepository.findForMacBooks()).thenReturn(List.of(storage));
		when(colorRepository.findForMacBooks()).thenReturn(List.of(color));
		when(siliconRepository.findForMacBooks()).thenReturn(List.of(silicon));
		when(memoryRepository.findForMacBooks()).thenReturn(List.of(memory));
		when(modelRepository.findAllMacBooks()).thenReturn(List.of());

		ModelReferenceData data = provider.getModelReferenceData(ModelCatalogDataProvider.ModelType.MACBOOK);

		assertThat(data.storages()).containsExactly(new ModelReferenceData.Storage(2, "512 GB"));
		assertThat(data.colors()).containsExactly(new ModelReferenceData.Color(3, "Silver"));
		assertThat(data.silicons()).containsExactly(new ModelReferenceData.Silicon(4, "M3"));
		assertThat(data.unifiedMemories()).containsExactly(new ModelReferenceData.Memory(5, "16 GB"));
		assertThat(data.models()).isEmpty();
		verify(storageRepository, never()).findForIPads();
		verify(colorRepository, never()).findForIPads();
		verify(siliconRepository, never()).findForIPads();
		verify(memoryRepository, never()).findForIPads();
		verify(modelRepository, never()).findAllIPads();
	}

	@Test
	void loadsOnlyTheIPadDataForTheTypeIPad() {
		ModelStorage storage = named(ModelStorage.class, 7, "256 GB");
		when(storageRepository.findForIPads()).thenReturn(List.of(storage));
		when(colorRepository.findForIPads()).thenReturn(List.of());
		when(siliconRepository.findForIPads()).thenReturn(List.of());
		when(memoryRepository.findForIPads()).thenReturn(List.of());
		when(modelRepository.findAllIPads()).thenReturn(List.of());

		ModelReferenceData data = provider.getModelReferenceData(ModelCatalogDataProvider.ModelType.IPAD);

		assertThat(data.storages()).containsExactly(new ModelReferenceData.Storage(7, "256 GB"));
		verify(storageRepository, never()).findForMacBooks();
		verify(modelRepository, never()).findAllMacBooks();
	}

	@Test
	void mergesBothListsForTheTypeAllSortedByIdWithoutDuplicates() {
		ModelStorage terabyte = named(ModelStorage.class, 3, "1 TB");
		ModelStorage macBookSmall = named(ModelStorage.class, 1, "256 GB");
		ModelStorage iPadSmall = named(ModelStorage.class, 1, "256 GB (iPad)");
		ModelStorage medium = named(ModelStorage.class, 2, "512 GB");
		when(storageRepository.findForMacBooks()).thenReturn(List.of(terabyte, macBookSmall));
		when(storageRepository.findForIPads()).thenReturn(List.of(iPadSmall, medium));
		when(colorRepository.findForMacBooks()).thenReturn(List.of());
		when(colorRepository.findForIPads()).thenReturn(List.of());
		when(siliconRepository.findForMacBooks()).thenReturn(List.of());
		when(siliconRepository.findForIPads()).thenReturn(List.of());
		when(memoryRepository.findForMacBooks()).thenReturn(List.of());
		when(memoryRepository.findForIPads()).thenReturn(List.of());
		when(modelRepository.findAllMacBooks()).thenReturn(List.of());
		when(modelRepository.findAllIPads()).thenReturn(List.of());

		ModelReferenceData data = provider.getModelReferenceData(ModelCatalogDataProvider.ModelType.ALL);

		assertThat(data.storages()).containsExactly(
			new ModelReferenceData.Storage(1, "256 GB"),
			new ModelReferenceData.Storage(2, "512 GB"),
			new ModelReferenceData.Storage(3, "1 TB"));
	}

	@Test
	void referencesTheHardwareOptionsOfEveryModel() {
		Model model = Model.reconstitute()
			.id(10).name("MacBook Pro 14").modelNumber("A2918")
			.releaseYear((short) 2023).releaseMonth((short) 11).displaySizeExact(new BigDecimal("14.2")).build();
		Model modelWithoutOptions = Model.reconstitute()
			.id(11).name("MacBook Air").modelNumber("A2681")
			.releaseYear((short) 2022).releaseMonth((short) 7).displaySizeExact(new BigDecimal("13.6")).build();
		when(modelRepository.findAllMacBooks()).thenReturn(List.of(model, modelWithoutOptions));
		when(storageRepository.findForMacBooks()).thenReturn(List.of());
		when(colorRepository.findForMacBooks()).thenReturn(List.of());
		when(siliconRepository.findForMacBooks()).thenReturn(List.of());
		when(memoryRepository.findForMacBooks()).thenReturn(List.of());
		when(siliconRepository.findIdsByModels(anyCollection())).thenReturn(Map.of(10, List.of(4)));
		when(colorRepository.findIdsByModels(anyCollection())).thenReturn(Map.of(10, List.of(3)));
		when(storageRepository.findIdsByModels(anyCollection())).thenReturn(Map.of(10, List.of(1, 2)));
		when(memoryRepository.findIdsByModels(anyCollection())).thenReturn(Map.of(10, List.of(5)));

		ModelReferenceData data = provider.getModelReferenceData(ModelCatalogDataProvider.ModelType.MACBOOK);

		assertThat(data.models()).containsExactly(
			new ModelReferenceData.Model(10, "A2918", "MacBook Pro 14", YearMonth.of(2023, 11),
				new BigDecimal("14.2"), List.of(4), List.of(3), List.of(1, 2), List.of(5)),
			new ModelReferenceData.Model(11, "A2681", "MacBook Air", YearMonth.of(2022, 7),
				new BigDecimal("13.6"), List.of(), List.of(), List.of(), List.of()));
	}
}