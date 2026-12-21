package at.reparierenstattwegwerfen.backoffice.model.internal.application.storage;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorage;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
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
class ModelStorageServiceTests {

	private final ModelStorageRepository repository = mock(ModelStorageRepository.class);
	private final ModelStorageService service = new ModelStorageService(repository);

	@Test
	void listsTheOptionsAsNamedReferences() {
		when(repository.findByModelAndAppleSilicon(2, 5)).thenReturn(List.of(ModelStorage.reconstitute().id(3).size((short) 256).unit(DataUnit.GIGABYTES).build(), ModelStorage.reconstitute().id(4).size((short) 512).unit(DataUnit.GIGABYTES).build()));

		assertThat(service.getStoragesForModelAndAppleSilicon(2, 5)).containsExactly(new NamedIdRef(3, "256 GB"), new NamedIdRef(4, "512 GB"));
	}

	@Test
	void resolvesASingleOptionAsNamedReference() {
		when(repository.getById(3)).thenReturn(ModelStorage.reconstitute().id(3).size((short) 256).unit(DataUnit.GIGABYTES).build());

		assertThat(service.getStorage(3)).isEqualTo(new NamedIdRef(3, "256 GB"));
	}
}