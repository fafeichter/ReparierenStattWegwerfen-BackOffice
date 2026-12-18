package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class PageResultTests {

	@Test
	void mapTransformsContentAndKeepsQueryAndTotal() {
		PageQuery query = new PageQuery(1, 3, List.of(new SortOrder("name", true)));
		PageResult<Integer> result = new PageResult<>(List.of(1, 2, 3), query, 42);

		PageResult<String> mapped = result.map(number -> "n" + number);

		assertThat(mapped.getContent()).containsExactly("n1", "n2", "n3");
		assertThat(mapped.getQuery()).isSameAs(query);
		assertThat(mapped.getTotalElements()).isEqualTo(42);
	}

	@Test
	void mapOnEmptyContentStaysEmpty() {
		PageResult<Integer> result = new PageResult<>(List.of(), new PageQuery(0, 10, List.of()), 0);

		assertThat(result.map(number -> "n" + number).getContent()).isEmpty();
	}
}