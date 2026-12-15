package at.reparierenstattwegwerfen.backoffice.databasemetrics;

import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Aspect
@Component
@Slf4j
@Profile("dev")
public class DatabaseMetricsLoggingAspect {

	private final Statistics stats;

	public DatabaseMetricsLoggingAspect(EntityManagerFactory emf) {
		this.stats = emf.unwrap(SessionFactory.class).getStatistics();
	}

	@Around("@annotation(at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics)")
	public Object logQueryStatistic(ProceedingJoinPoint pjp) throws Throwable {
		StatementCountingInspector.reset();

		// global Hibernate statistics snapshot
		boolean statsEnabled = stats.isStatisticsEnabled();
		long entitiesBefore = statsEnabled ? stats.getEntityLoadCount() : 0;
		long collectionsBefore = statsEnabled ? stats.getCollectionLoadCount() : 0;
		long queryRowsBefore = statsEnabled ? totalQueryRows() : 0;

		try {
			return pjp.proceed();
		} finally {
			StringBuilder msg = new StringBuilder()
				.append(pjp.getSignature().toShortString())
				.append(" -> statements=").append(StatementCountingInspector.get());

			if (statsEnabled) {
				msg.append(", queryRows=").append(totalQueryRows() - queryRowsBefore)
					.append(", entitiesLoaded=").append(stats.getEntityLoadCount() - entitiesBefore)
					.append(", collectionsLoaded=").append(stats.getCollectionLoadCount() - collectionsBefore);
			}

			log.info(msg.toString());
		}
	}

	private long totalQueryRows() {
		return Arrays.stream(stats.getQueries())
			.mapToLong(query -> stats.getQueryStatistics(query).getExecutionRowCount())
			.sum();
	}
}