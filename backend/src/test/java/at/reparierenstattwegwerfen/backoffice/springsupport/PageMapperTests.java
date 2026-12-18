package at.reparierenstattwegwerfen.backoffice.springsupport;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.SortOrder;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class PageMapperTests {

	@Test
	void pageableRoundTripKeepsPagingAndSorting() {
		Pageable pageable = PageRequest.of(2, 20, Sort.by(Sort.Order.desc("date"), Sort.Order.asc("id")));

		PageQuery query = PageMapper.toQuery(pageable);
		Pageable back = PageMapper.toPageable(query);

		assertThat(query.getPage()).isEqualTo(2);
		assertThat(query.getSize()).isEqualTo(20);
		assertThat(query.getSort()).containsExactly(new SortOrder("date", true), new SortOrder("id", false));
		assertThat(back).isEqualTo(pageable);
	}

	@Test
	void unsortedPageableStaysUnsorted() {
		PageQuery query = PageMapper.toQuery(PageRequest.of(0, 5));

		assertThat(query.getSort()).isEmpty();
		assertThat(PageMapper.toPageable(query).getSort().isUnsorted()).isTrue();
	}

	@Test
	void resultConvertsToSpringPage() {
		PageQuery query = new PageQuery(1, 2, List.of());
		PageResult<String> result = new PageResult<>(List.of("a", "b"), query, 7);

		var page = PageMapper.toPage(result);

		assertThat(page.getContent()).containsExactly("a", "b");
		assertThat(page.getTotalElements()).isEqualTo(7);
		assertThat(page.getNumber()).isEqualTo(1);
		assertThat(PageMapper.toResult(new PageImpl<>(List.of("x")), query).getContent()).containsExactly("x");
	}

	@Test
	void mappedResultKeepsTotals() {
		PageQuery query = new PageQuery(0, 10, List.of());

		PageResult<Integer> mapped = new PageResult<>(List.of("a", "bb"), query, 2).map(String::length);

		assertThat(mapped.getContent()).containsExactly(1, 2);
		assertThat(mapped.getTotalElements()).isEqualTo(2);
	}
}