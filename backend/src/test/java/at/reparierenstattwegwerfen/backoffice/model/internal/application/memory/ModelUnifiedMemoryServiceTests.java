package at.reparierenstattwegwerfen.backoffice.model.internal.application.memory;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemory;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class ModelUnifiedMemoryServiceTests {

	private final ModelAppleSiliconUnifiedMemoryRepository repository = mock(ModelAppleSiliconUnifiedMemoryRepository.class);
	private final ModelUnifiedMemoryService service = new ModelUnifiedMemoryService(repository);

	@Test
	void listsTheOptionsAsNamedReferences() {
		when(repository.findByModelAndAppleSilicon(2, 5)).thenReturn(List.of(ModelAppleSiliconUnifiedMemory.reconstitute().id(3).size((short) 256).unit(DataUnit.GIGABYTES).build(), ModelAppleSiliconUnifiedMemory.reconstitute().id(4).size((short) 512).unit(DataUnit.GIGABYTES).build()));

		assertThat(service.getUnifiedMemoriesForModelAndAppleSilicon(2, 5)).containsExactly(new NamedIdRef(3, "256 GB"), new NamedIdRef(4, "512 GB"));
	}

	@Test
	void resolvesASingleOptionAsNamedReference() {
		when(repository.getById(3)).thenReturn(ModelAppleSiliconUnifiedMemory.reconstitute().id(3).size((short) 256).unit(DataUnit.GIGABYTES).build());

		assertThat(service.getUnifiedMemory(3)).isEqualTo(new NamedIdRef(3, "256 GB"));
	}
}