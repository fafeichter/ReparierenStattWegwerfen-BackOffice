package at.reparierenstattwegwerfen.backoffice.databasemetrics.internal;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class StatementCountingInspectorTests {

	private final StatementCountingInspector inspector = new StatementCountingInspector();

	@Test
	void countsInspectedStatementsAndReturnsThemUnchanged() {
		StatementCountingInspector.reset();

		assertThat(inspector.inspect("select 1")).isEqualTo("select 1");
		assertThat(inspector.inspect("select 2")).isEqualTo("select 2");

		assertThat(StatementCountingInspector.currentCount()).isEqualTo(2);
	}

	@Test
	void startsCountingFromZeroAfterAReset() {
		inspector.inspect("select 1");

		StatementCountingInspector.reset();

		assertThat(StatementCountingInspector.currentCount()).isZero();
	}
}