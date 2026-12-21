package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelMatch;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.dto.ModelMatchLlmResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class ModelMatchMapperTests {

	private final ModelRepository modelRepository = mock(ModelRepository.class);
	private final ModelColorRepository colorRepository = mock(ModelColorRepository.class);
	private final ModelAppleSiliconRepository siliconRepository = mock(ModelAppleSiliconRepository.class);
	private final ModelStorageRepository storageRepository = mock(ModelStorageRepository.class);
	private final ModelAppleSiliconUnifiedMemoryRepository memoryRepository =
		mock(ModelAppleSiliconUnifiedMemoryRepository.class);
	private final ModelMatchMapper mapper = new ModelMatchMapperImpl(new ModelMatchReferenceResolver(
		modelRepository, colorRepository, siliconRepository, storageRepository, memoryRepository));

	@Test
	void resolvesEveryReferenceAndUnwrapsTheOptionalValues() {
		when(modelRepository.getById(1)).thenReturn(Model.reconstitute().id(1).name("MacBook Pro 14").build());
		when(colorRepository.getById(2)).thenReturn(ModelColor.reconstitute().id(2).name("Space Black").build());
		when(siliconRepository.getById(3)).thenReturn(ModelAppleSilicon.reconstitute().id(3).name("M3 Pro").build());
		when(storageRepository.getById(4))
			.thenReturn(ModelStorage.reconstitute().id(4).size((short) 512).unit(DataUnit.GIGABYTES).build());
		when(memoryRepository.getById(5)).thenReturn(
			ModelAppleSiliconUnifiedMemory.reconstitute().id(5).size((short) 18).unit(DataUnit.GIGABYTES).build());

		ModelMatch match = mapper.toDomain(new ModelMatchLlmResponse(1, Optional.of(3), Optional.of(2),
			Optional.of(4), Optional.of(5), Optional.of(88), Optional.of(150), Optional.of("C02ABCDE1234"),
			Optional.of("Display flickers"), Optional.of("Erika"), Optional.of("Musterfrau"), 90, List.of(7, 8)));

		assertThat(match.getModel().getName()).isEqualTo("MacBook Pro 14");
		assertThat(match.getModelColor().getName()).isEqualTo("Space Black");
		assertThat(match.getModelAppleSilicon().getName()).isEqualTo("M3 Pro");
		assertThat(match.getModelStorage().getName()).isEqualTo("512 GB");
		assertThat(match.getModelAppleSiliconUnifiedMemory().getName()).isEqualTo("18 GB");
		assertThat(match.getBatteryMaximumCapacity()).isEqualTo(88);
		assertThat(match.getBatteryCycleCount()).isEqualTo(150);
		assertThat(match.getSerialNumber()).isEqualTo("C02ABCDE1234");
		assertThat(match.getReportedDefect()).isEqualTo("Display flickers");
		assertThat(match.getSellerFirstName()).isEqualTo("Erika");
		assertThat(match.getSellerLastName()).isEqualTo("Musterfrau");
		assertThat(match.getConfidence()).isEqualTo(90);
	}

	@Test
	void absentOptionalValuesBecomeNullAndAbsentSellerNamesBecomeNotAvailable() {
		when(modelRepository.getById(1)).thenReturn(Model.reconstitute().id(1).name("MacBook Pro 14").build());

		ModelMatch match = mapper.toDomain(new ModelMatchLlmResponse(1, Optional.empty(), Optional.empty(),
			Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
			Optional.empty(), Optional.empty(), Optional.empty(), 40, List.of()));

		assertThat(match.getModel().getName()).isEqualTo("MacBook Pro 14");
		assertThat(match.getModelColor()).isNull();
		assertThat(match.getModelAppleSilicon()).isNull();
		assertThat(match.getModelStorage()).isNull();
		assertThat(match.getModelAppleSiliconUnifiedMemory()).isNull();
		assertThat(match.getBatteryMaximumCapacity()).isNull();
		assertThat(match.getBatteryCycleCount()).isNull();
		assertThat(match.getSerialNumber()).isNull();
		assertThat(match.getReportedDefect()).isNull();
		assertThat(match.getSellerFirstName()).isEqualTo("N/A");
		assertThat(match.getSellerLastName()).isEqualTo("N/A");
		verifyNoInteractions(colorRepository, siliconRepository, storageRepository, memoryRepository);
	}
}