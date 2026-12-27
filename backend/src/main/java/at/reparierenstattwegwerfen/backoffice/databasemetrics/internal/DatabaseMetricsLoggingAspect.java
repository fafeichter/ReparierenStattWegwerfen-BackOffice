package at.reparierenstattwegwerfen.backoffice.databasemetrics.internal;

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

	private final Statistics hibernateStats;

	public DatabaseMetricsLoggingAspect(EntityManagerFactory emf) {
		this.hibernateStats = emf.unwrap(SessionFactory.class).getStatistics();
	}

	@Around("@annotation(at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics)")
	public Object logQueryStatistic(ProceedingJoinPoint pjp) throws Throwable {
		StatementCountingInspector.reset();

		// global Hibernate statistics snapshot
		boolean hibernateStatsEnabled = hibernateStats.isStatisticsEnabled();
		long entitiesBefore = hibernateStatsEnabled ? hibernateStats.getEntityLoadCount() : 0;
		long collectionsBefore = hibernateStatsEnabled ? hibernateStats.getCollectionLoadCount() : 0;
		long queryRowsBefore = hibernateStatsEnabled ? totalQueryRows() : 0;

		try {
			return pjp.proceed();
		} finally {
			StringBuilder msg = new StringBuilder()
				.append(pjp.getSignature().toShortString())
				.append(" -> statements=").append(StatementCountingInspector.currentCount());

			if (hibernateStatsEnabled) {
				msg.append(", queryRows=").append(totalQueryRows() - queryRowsBefore)
					.append(", entitiesLoaded=").append(hibernateStats.getEntityLoadCount() - entitiesBefore)
					.append(", collectionsLoaded=").append(hibernateStats.getCollectionLoadCount() - collectionsBefore);
			}

			log.debug(msg.toString());
		}
	}

	private long totalQueryRows() {
		return Arrays.stream(hibernateStats.getQueries())
			.mapToLong(query -> hibernateStats.getQueryStatistics(query).getExecutionRowCount())
			.sum();
	}
}