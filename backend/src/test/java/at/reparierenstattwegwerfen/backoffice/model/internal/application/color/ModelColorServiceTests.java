package at.reparierenstattwegwerfen.backoffice.model.internal.application.color;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColor;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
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
class ModelColorServiceTests {

	private final ModelColorRepository repository = mock(ModelColorRepository.class);
	private final ModelColorService service = new ModelColorService(repository);

	@Test
	void listsTheOptionsAsNamedReferences() {
		when(repository.findByModel(2)).thenReturn(List.of(ModelColor.reconstitute().id(3).name("Space Black").build(), ModelColor.reconstitute().id(4).name("Silver").build()));

		assertThat(service.getColorsForModel(2)).containsExactly(new NamedIdRef(3, "Space Black"), new NamedIdRef(4, "Silver"));
	}

	@Test
	void resolvesASingleOptionAsNamedReference() {
		when(repository.getById(3)).thenReturn(ModelColor.reconstitute().id(3).name("Space Black").build());

		assertThat(service.getColor(3)).isEqualTo(new NamedIdRef(3, "Space Black"));
	}
}