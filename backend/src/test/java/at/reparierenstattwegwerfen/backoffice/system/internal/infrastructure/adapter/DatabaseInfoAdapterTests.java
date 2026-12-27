package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DatabaseInfoAdapterTests {

	private final EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
	private final Connection connection = mock(Connection.class);
	private final DatabaseMetaData metaData = mock(DatabaseMetaData.class);

	private void givenConnection(DataSource dataSource, int isolation) throws SQLException {
		when(dataSource.getConnection()).thenReturn(connection);
		when(connection.getMetaData()).thenReturn(metaData);
		when(connection.getTransactionIsolation()).thenReturn(isolation);
		when(metaData.getURL()).thenReturn("jdbc:postgresql://localhost/backoffice");
		when(metaData.getDatabaseProductName()).thenReturn("PostgreSQL");
		when(metaData.getDatabaseProductVersion()).thenReturn("17.2");
		SessionFactoryImplementor sessionFactory = mock(SessionFactoryImplementor.class, RETURNS_DEEP_STUBS);
		when(sessionFactory.getSessionFactoryOptions().getDefaultBatchFetchSize()).thenReturn(16);
		when(entityManagerFactory.unwrap(SessionFactoryImplementor.class)).thenReturn(sessionFactory);
	}

	@Test
	void reportsTheDatabaseWithoutConnectionPoolForOtherDataSources() throws SQLException {
		DataSource dataSource = mock(DataSource.class);
		givenConnection(dataSource, Connection.TRANSACTION_READ_COMMITTED);
		DatabaseInfoAdapter adapter = new DatabaseInfoAdapter(dataSource, entityManagerFactory);
		adapter.init();

		assertThat(adapter.getDatabaseInfo()).isEqualTo(SystemInfoDetails.DatabaseInfo.builder()
			.name("PostgreSQL")
			.url("jdbc:postgresql://localhost/backoffice")
			.version("17.2")
			.isolationLevel("READ_COMMITTED")
			.batchFetchSize(16)
			.build());
	}

	@ParameterizedTest
	@CsvSource({
		"1, READ_UNCOMMITTED",
		"2, READ_COMMITTED",
		"4, REPEATABLE_READ",
		"8, SERIALIZABLE",
		"0, NONE"
	})
	void translatesTheIsolationLevel(int isolation, String expected) throws SQLException {
		DataSource dataSource = mock(DataSource.class);
		givenConnection(dataSource, isolation);
		DatabaseInfoAdapter adapter = new DatabaseInfoAdapter(dataSource, entityManagerFactory);
		adapter.init();

		assertThat(adapter.getDatabaseInfo().getIsolationLevel()).isEqualTo(expected);
	}

	@Test
	void reportsTheHikariConnectionPool() throws SQLException {
		HikariDataSource dataSource = mock(HikariDataSource.class);
		HikariPoolMXBean pool = mock(HikariPoolMXBean.class);
		givenConnection(dataSource, Connection.TRANSACTION_READ_COMMITTED);
		when(dataSource.getHikariPoolMXBean()).thenReturn(pool);
		when(dataSource.getMaximumPoolSize()).thenReturn(10);
		when(dataSource.getMinimumIdle()).thenReturn(2);
		when(dataSource.getIdleTimeout()).thenReturn(600000L);
		when(dataSource.getMaxLifetime()).thenReturn(1800000L);
		when(dataSource.getConnectionTimeout()).thenReturn(30000L);
		when(dataSource.getLeakDetectionThreshold()).thenReturn(5000L);
		when(dataSource.getInitializationFailTimeout()).thenReturn(50000L);
		when(pool.getActiveConnections()).thenReturn(1);
		when(pool.getIdleConnections()).thenReturn(2);
		when(pool.getTotalConnections()).thenReturn(3);
		DatabaseInfoAdapter adapter = new DatabaseInfoAdapter(dataSource, entityManagerFactory);
		adapter.init();

		assertThat(adapter.getDatabaseInfo().getConnectionPool()).isEqualTo(SystemInfoDetails.ConnectionPoolInfo.builder()
			.maximumPoolSize(10)
			.minimumIdle(2)
			.idleTimeout(600000L)
			.maxLifetime(1800000L)
			.connectionTimeout(30000L)
			.leakDetectionThreshold(5000L)
			.initializationFailTimeout(50000L)
			.activeConnections(1)
			.idleConnections(2)
			.totalConnections(3)
			.build());
	}
}