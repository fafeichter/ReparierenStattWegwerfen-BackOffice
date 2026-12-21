package at.reparierenstattwegwerfen.backoffice.databasemetrics.internal;

import jakarta.persistence.EntityManagerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.hibernate.SessionFactory;
import org.hibernate.stat.QueryStatistics;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DatabaseMetricsLoggingAspectTests {

	private final EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
	private final SessionFactory sessionFactory = mock(SessionFactory.class);
	private final Statistics statistics = mock(Statistics.class);
	private final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
	private final Signature signature = mock(Signature.class);

	private DatabaseMetricsLoggingAspect aspect() {
		when(entityManagerFactory.unwrap(SessionFactory.class)).thenReturn(sessionFactory);
		when(sessionFactory.getStatistics()).thenReturn(statistics);
		when(joinPoint.getSignature()).thenReturn(signature);
		when(signature.toShortString()).thenReturn("ModelService.getModelDetails(..)");
		return new DatabaseMetricsLoggingAspect(entityManagerFactory);
	}

	@Test
	void returnsTheResultWhenStatisticsAreDisabled() throws Throwable {
		DatabaseMetricsLoggingAspect aspect = aspect();
		when(statistics.isStatisticsEnabled()).thenReturn(false);
		when(joinPoint.proceed()).thenReturn("result");

		assertThat(aspect.logQueryStatistic(joinPoint)).isEqualTo("result");
		verify(joinPoint).getSignature();
	}

	@Test
	void returnsTheResultWhenStatisticsAreEnabled() throws Throwable {
		DatabaseMetricsLoggingAspect aspect = aspect();
		QueryStatistics queryStatistics = mock(QueryStatistics.class);
		when(statistics.isStatisticsEnabled()).thenReturn(true);
		when(statistics.getQueries()).thenReturn(new String[]{"select 1"});
		when(statistics.getQueryStatistics("select 1")).thenReturn(queryStatistics);
		when(queryStatistics.getExecutionRowCount()).thenReturn(4L, 9L);
		when(statistics.getEntityLoadCount()).thenReturn(1L, 3L);
		when(statistics.getCollectionLoadCount()).thenReturn(0L, 2L);
		when(joinPoint.proceed()).thenReturn("result");

		assertThat(aspect.logQueryStatistic(joinPoint)).isEqualTo("result");
		verify(statistics, times(2)).getQueries();
	}

	@Test
	void rethrowsFailuresOfTheAdvisedMethod() throws Throwable {
		DatabaseMetricsLoggingAspect aspect = aspect();
		IllegalStateException failure = new IllegalStateException("boom");
		when(statistics.isStatisticsEnabled()).thenReturn(false);
		when(joinPoint.proceed()).thenThrow(failure);

		assertThatThrownBy(() -> aspect.logQueryStatistic(joinPoint)).isSameAs(failure);
	}
}