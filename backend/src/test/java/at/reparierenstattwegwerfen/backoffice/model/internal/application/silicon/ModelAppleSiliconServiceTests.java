package at.reparierenstattwegwerfen.backoffice.model.internal.application.silicon;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSilicon;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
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
class ModelAppleSiliconServiceTests {

	private final ModelAppleSiliconRepository repository = mock(ModelAppleSiliconRepository.class);
	private final ModelAppleSiliconService service = new ModelAppleSiliconService(repository);

	@Test
	void listsTheOptionsAsNamedReferences() {
		when(repository.findByModel(2)).thenReturn(List.of(ModelAppleSilicon.reconstitute().id(3).name("M3").build(), ModelAppleSilicon.reconstitute().id(4).name("M3 Pro").build()));

		assertThat(service.getAllAppleSiliconsForModel(2)).containsExactly(new NamedIdRef(3, "M3"), new NamedIdRef(4, "M3 Pro"));
	}

	@Test
	void resolvesASingleOptionAsNamedReference() {
		when(repository.getById(3)).thenReturn(ModelAppleSilicon.reconstitute().id(3).name("M3").build());

		assertThat(service.getAppleSilicon(3)).isEqualTo(new NamedIdRef(3, "M3"));
	}
}