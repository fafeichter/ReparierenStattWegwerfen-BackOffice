package at.reparierenstattwegwerfen.backoffice.sparepart.internal.application;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain.SparePart;
import at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain.SparePartRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class SparePartServiceTests {

	private final SparePartRepository repository = mock(SparePartRepository.class);
	private final SparePartService service = new SparePartService(repository);

	@Test
	void resolvesASparePartAsNamedReference() {
		when(repository.getById(3)).thenReturn(SparePart.reconstitute().id(3).name("Battery").sortOrder(1).build());

		assertThat(service.getSparePartById(3)).isEqualTo(new NamedIdRef(3, "Battery"));
	}

	@Test
	void listsSparePartsOfASeriesExcludingGivenIds() {
		when(repository.findForModelSeriesExcluding(2, Set.of(3))).thenReturn(List.of(
			SparePart.reconstitute().id(4).name("Display").sortOrder(2).build()));

		assertThat(service.getSparePartsForModelSeriesExcluding(2, Set.of(3)))
			.containsExactly(new NamedIdRef(4, "Display"));
	}
}