package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class PageQueryTests {

	@Test
	void offsetIsPageTimesSize() {
		assertThat(new PageQuery(0, 20, List.of()).getOffset()).isZero();
		assertThat(new PageQuery(3, 20, List.of()).getOffset()).isEqualTo(60);
	}

	@Test
	void offsetDoesNotOverflowForLargePages() {
		assertThat(new PageQuery(Integer.MAX_VALUE, 50, List.of()).getOffset()).isEqualTo(107_374_182_350L);
	}
}