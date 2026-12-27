package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Component
@RequiredArgsConstructor
public class DatabaseInfoAdapter {

	private final DataSource dataSource;
	private final EntityManagerFactory entityManagerFactory;

	private String cachedDatabaseName;
	private String cachedDatabaseVersion;
	private String cachedDatabaseUrl;
	private String cachedIsolationLevel;
	private Integer cachedBatchFetchSize;

	private static String toIsolationLevelName(int isolationLevel) {
		return switch (isolationLevel) {
			case Connection.TRANSACTION_READ_UNCOMMITTED -> "READ_UNCOMMITTED";
			case Connection.TRANSACTION_READ_COMMITTED -> "READ_COMMITTED";
			case Connection.TRANSACTION_REPEATABLE_READ -> "REPEATABLE_READ";
			case Connection.TRANSACTION_SERIALIZABLE -> "SERIALIZABLE";
			default -> "NONE";
		};
	}

	@PostConstruct
	void init() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			DatabaseMetaData metaData = connection.getMetaData();

			this.cachedDatabaseUrl = metaData.getURL();
			this.cachedDatabaseName = metaData.getDatabaseProductName();
			this.cachedDatabaseVersion = metaData.getDatabaseProductVersion();
			this.cachedIsolationLevel = toIsolationLevelName(connection.getTransactionIsolation());
		}

		this.cachedBatchFetchSize = entityManagerFactory.unwrap(SessionFactoryImplementor.class)
			.getSessionFactoryOptions().getDefaultBatchFetchSize();
	}

	SystemInfoDetails.DatabaseInfo getDatabaseInfo() {
		SystemInfoDetails.ConnectionPoolInfo connectionPoolInfo = getConnectionPoolInfo();

		return SystemInfoDetails.DatabaseInfo.builder()
			.name(cachedDatabaseName)
			.url(cachedDatabaseUrl)
			.version(cachedDatabaseVersion)
			.isolationLevel(cachedIsolationLevel)
			.batchFetchSize(cachedBatchFetchSize)
			.connectionPool(connectionPoolInfo)
			.build();
	}

	private SystemInfoDetails.ConnectionPoolInfo getConnectionPoolInfo() {
		if (!(dataSource instanceof HikariDataSource hikari)) {
			return null;
		}

		HikariPoolMXBean pool = hikari.getHikariPoolMXBean();

		return SystemInfoDetails.ConnectionPoolInfo.builder()
			.maximumPoolSize(hikari.getMaximumPoolSize())
			.minimumIdle(hikari.getMinimumIdle())
			.idleTimeout(hikari.getIdleTimeout())
			.maxLifetime(hikari.getMaxLifetime())
			.connectionTimeout(hikari.getConnectionTimeout())
			.leakDetectionThreshold(hikari.getLeakDetectionThreshold())
			.initializationFailTimeout(hikari.getInitializationFailTimeout())
			.activeConnections(pool.getActiveConnections())
			.idleConnections(pool.getIdleConnections())
			.totalConnections(pool.getTotalConnections())
			.build();
	}
}