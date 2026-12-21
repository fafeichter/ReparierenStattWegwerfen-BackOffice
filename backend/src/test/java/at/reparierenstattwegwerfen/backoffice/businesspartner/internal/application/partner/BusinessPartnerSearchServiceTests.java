package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerSearchServiceTests {

	private final BusinessPartnerRepository repository = mock(BusinessPartnerRepository.class);
	private final BusinessPartnerSearchService service =
		new BusinessPartnerSearchService(repository, new BusinessPartnerDetailsMapper());

	@Test
	void searchesAndMapsThePageToSummaries() {
		PageQuery query = new PageQuery(0, 10, List.of());
		BusinessPartnerPerson person = BusinessPartnerPerson.reconstitute().id(5).firstName("Max").lastName("Mustermann").build();
		when(repository.search(query)).thenReturn(new PageResult<>(List.of(person), query, 1));

		PageResult<BusinessPartnerSummary> result = service.search(query);

		assertThat(result.getTotalElements()).isEqualTo(1);
		assertThat(result.getContent()).containsExactly(BusinessPartnerSummary.Person.builder()
			.id(5)
			.firstName("Max")
			.lastName("Mustermann")
			.scammer(false)
			.build());
	}
}