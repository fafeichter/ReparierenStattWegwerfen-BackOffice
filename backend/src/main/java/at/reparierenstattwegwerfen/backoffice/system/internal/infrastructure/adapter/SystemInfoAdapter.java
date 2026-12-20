package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoPort;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventRetryLimit;
import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event.CompletedEventCleanupJob;
import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event.FailedEventRetryJob;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.SpringVersion;
import org.springframework.core.env.Environment;
import org.springframework.messaging.simp.user.SimpSession;
import org.springframework.messaging.simp.user.SimpSubscription;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.config.WebSocketMessageBrokerStats;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * @author Fabian Feichter
 * @since 07.11.2026
 */
@Component
@RequiredArgsConstructor
public class SystemInfoAdapter implements SystemInfoPort {

	private static final String PROD_PROFILE = "prod";
	private static final String TEST_DATA_PROFILE = "test-data";
	private static final String COMPLETION_MODE_PROPERTY = "spring.modulith.events.completion-mode";
	private static final String DEFAULT_COMPLETION_MODE = "update";
	private static final String REPUBLISH_ON_RESTART_PROPERTY =
		"spring.modulith.events.republish-outstanding-events-on-restart";

	private final Environment environment;
	private final DataSource dataSource;
	private final EntityManagerFactory entityManagerFactory;
	private final WebSocketMessageBrokerStats webSocketStats;
	private final SimpUserRegistry webSocketRegistry;

	@Qualifier("openAiChatModel")
	private final OpenAiChatModel openAiChatModel;

	@Qualifier("googleGenAiChatModel")
	private final GoogleGenAiChatModel geminiChatModel;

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

	@Override
	public SystemInfoDetails getSystemInfo() {
		return SystemInfoDetails.builder()
			.spring(getSpringInfo())
			.javaInfo(getJavaInfo())
			.os(getOsInfo())
			.database(getDatabaseInfo())
			.webSocket(getWebSocketInfo())
			.aiModels(getAiModelsInfo())
			.asyncEvents(getAsyncEventsInfo())
			.build();
	}

	@Override
	public Boolean isRunningOnProdDbAndData() {
		boolean isRunningInProductionSystem = environment.matchesProfiles(PROD_PROFILE);
		boolean isRunningWithTestData = environment.matchesProfiles(TEST_DATA_PROFILE);

		return isRunningInProductionSystem && !isRunningWithTestData;
	}

	private SystemInfoDetails.SpringInfo getSpringInfo() {
		return SystemInfoDetails.SpringInfo.builder()
			.bootVersion(SpringBootVersion.getVersion())
			.frameworkVersion(SpringVersion.getVersion())
			.activeProfiles(environment.getActiveProfiles())
			.build();
	}

	private SystemInfoDetails.JavaInfo getJavaInfo() {
		return SystemInfoDetails.JavaInfo.builder()
			.version(System.getProperty("java.version"))
			.vendor(System.getProperty("java.vendor"))
			.runtimeName(System.getProperty("java.runtime.name"))
			.build();
	}

	private SystemInfoDetails.OsInfo getOsInfo() {
		return SystemInfoDetails.OsInfo.builder()
			.name(System.getProperty("os.name"))
			.version(System.getProperty("os.version"))
			.arch(System.getProperty("os.arch"))
			.build();
	}

	private SystemInfoDetails.DatabaseInfo getDatabaseInfo() {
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

	private SystemInfoDetails.WebSocketInfo getWebSocketInfo() {
		SystemInfoDetails.StompInfo stompInfo = SystemInfoDetails.StompInfo.builder()
			.activeSessions(Objects.requireNonNull(webSocketStats.getWebSocketSessionStats()).getWebSocketSessions())
			.userSessions(getUserSessions())
			.subscribedTopics(getSubscribedTopics())
			.build();

		return SystemInfoDetails.WebSocketInfo.builder().stomp(stompInfo).build();
	}

	private Map<String, Long> getSubscribedTopics() {
		return webSocketRegistry.getUsers()
			.stream()
			.flatMap(user -> user.getSessions().stream())
			.flatMap(session -> session.getSubscriptions().stream())
			.collect(Collectors.groupingBy(
				SimpSubscription::getDestination,
				TreeMap::new,
				Collectors.counting()));
	}

	private Map<String, List<String>> getUserSessions() {
		return webSocketRegistry.getUsers()
			.stream()
			.collect(Collectors.toMap(
				SimpUser::getName,
				user -> user.getSessions().stream()
					.map(SimpSession::getId)
					.collect(Collectors.toList()),
				(user1, user2) -> user1,
				TreeMap::new));
	}

	SystemInfoDetails.AsyncEventsInfo getAsyncEventsInfo() {
		SystemInfoDetails.AsyncEventsRetryInfo retryInfo = SystemInfoDetails.AsyncEventsRetryInfo.builder()
			.limit(AsyncEventRetryLimit.MAX_COMPLETION_ATTEMPTS)
			.intervalMinutes(Duration.parse(FailedEventRetryJob.INTERVAL).toMinutes())
			.build();
		SystemInfoDetails.CompletedEventsCleanupInfo completedEventsCleanupInfo =
			SystemInfoDetails.CompletedEventsCleanupInfo.builder()
				.deleteAfterDays(CompletedEventCleanupJob.RETENTION.toDays())
				.schedule(CompletedEventCleanupJob.CRON)
				.build();

		return SystemInfoDetails.AsyncEventsInfo.builder()
			.completionMode(environment.getProperty(COMPLETION_MODE_PROPERTY, DEFAULT_COMPLETION_MODE))
			.republishOutstandingEventsOnRestart(
				environment.getProperty(REPUBLISH_ON_RESTART_PROPERTY, Boolean.class, false))
			.retry(retryInfo)
			.completedEventsCleanup(completedEventsCleanupInfo)
			.build();
	}

	private SystemInfoDetails.AiModelsInfo getAiModelsInfo() {
		SystemInfoDetails.OpenAiModelInfo openAiModelInfo = getOpenAiModelInfo();
		SystemInfoDetails.GeminiModelInfo geminiModelInfo = getGeminiModelInfo();

		return SystemInfoDetails.AiModelsInfo.builder()
			.openAiModel(openAiModelInfo)
			.geminiModel(geminiModelInfo)
			.build();
	}

	private SystemInfoDetails.OpenAiModelInfo getOpenAiModelInfo() {
		OpenAiChatOptions openAiModelOptions = openAiChatModel.getOptions();

		return SystemInfoDetails.OpenAiModelInfo.builder()
			.model(openAiModelOptions.getModel())
			.reasoningEffort(openAiModelOptions.getReasoningEffort())
			.temperature(openAiModelOptions.getTemperature())
			.serviceTier(openAiModelOptions.getServiceTier())
			.build();
	}

	private SystemInfoDetails.GeminiModelInfo getGeminiModelInfo() {
		GoogleGenAiChatOptions geminiModelOptions = geminiChatModel.getOptions();

		return SystemInfoDetails.GeminiModelInfo.builder()
			.model(geminiModelOptions.getModel())
			.thinkingLevel(geminiModelOptions.getThinkingLevel() != null ? geminiModelOptions.getThinkingLevel().name() : null)
			.temperature(geminiModelOptions.getTemperature())
			.serviceTier(geminiModelOptions.getServiceTier() != null ? geminiModelOptions.getServiceTier().getValue() : null)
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
			.activeConnections(pool.getActiveConnections())
			.idleConnections(pool.getIdleConnections())
			.totalConnections(pool.getTotalConnections())
			.build();
	}
}