package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.systeminfo;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfoView;
import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.out.SystemInfoPort;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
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

	private final Environment environment;
	private final DataSource dataSource;
	private final WebSocketMessageBrokerStats webSocketStats;
	private final SimpUserRegistry webSocketRegistry;

	@Qualifier("openAiChatModel")
	private final OpenAiChatModel openAiChatModel;

	@Qualifier("googleGenAiChatModel")
	private final GoogleGenAiChatModel geminiChatModel;

	private String cachedDatabaseName;
	private String cachedDatabaseVersion;
	private String cachedDatabaseUrl;

	@PostConstruct
	void init() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			DatabaseMetaData metaData = connection.getMetaData();

			this.cachedDatabaseUrl = metaData.getURL();
			this.cachedDatabaseName = metaData.getDatabaseProductName();
			this.cachedDatabaseVersion = metaData.getDatabaseProductVersion();
		}
	}

	@Override
	public SystemInfoView getSystemInfo() {
		return SystemInfoView.builder()
			.spring(getSpringInfo())
			.javaInfo(getJavaInfo())
			.os(getOsInfo())
			.database(getDatabaseInfo())
			.webSocket(getWebSocketInfo())
			.aiModels(getAiModelsInfo())
			.build();
	}

	@Override
	public Boolean isRunningOnProdDbAndData() {
		boolean isRunningInProductionSystem = environment.matchesProfiles(PROD_PROFILE);
		boolean isRunningWithTestData = environment.matchesProfiles(TEST_DATA_PROFILE);

		return isRunningInProductionSystem && !isRunningWithTestData;
	}

	private SystemInfoView.SpringInfo getSpringInfo() {
		return SystemInfoView.SpringInfo.builder()
			.bootVersion(SpringBootVersion.getVersion())
			.frameworkVersion(SpringVersion.getVersion())
			.activeProfiles(environment.getActiveProfiles())
			.build();
	}

	private SystemInfoView.JavaInfo getJavaInfo() {
		return SystemInfoView.JavaInfo.builder()
			.version(System.getProperty("java.version"))
			.vendor(System.getProperty("java.vendor"))
			.runtimeName(System.getProperty("java.runtime.name"))
			.build();
	}

	private SystemInfoView.OsInfo getOsInfo() {
		return SystemInfoView.OsInfo.builder()
			.name(System.getProperty("os.name"))
			.version(System.getProperty("os.version"))
			.arch(System.getProperty("os.arch"))
			.build();
	}

	private SystemInfoView.DatabaseInfo getDatabaseInfo() {
		SystemInfoView.ConnectionPoolInfo connectionPoolInfo = getConnectionPoolInfo();

		return SystemInfoView.DatabaseInfo.builder()
			.name(cachedDatabaseName)
			.url(cachedDatabaseUrl)
			.version(cachedDatabaseVersion)
			.connectionPool(connectionPoolInfo)
			.build();
	}

	private SystemInfoView.WebSocketInfo getWebSocketInfo() {
		SystemInfoView.StompInfo stompInfo = SystemInfoView.StompInfo.builder()
			.activeSessions(Objects.requireNonNull(webSocketStats.getWebSocketSessionStats()).getWebSocketSessions())
			.userSessions(getUserSessions())
			.subscribedTopics(getSubscribedTopics())
			.build();

		return SystemInfoView.WebSocketInfo.builder().stomp(stompInfo).build();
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

	private SystemInfoView.AiModelsInfo getAiModelsInfo() {
		SystemInfoView.OpenAiModelInfo openAiModelInfo = getOpenAiModelInfo();
		SystemInfoView.GeminiModelInfo geminiModelInfo = getGeminiModelInfo();

		return SystemInfoView.AiModelsInfo.builder()
			.openAiModel(openAiModelInfo)
			.geminiModel(geminiModelInfo)
			.build();
	}

	private SystemInfoView.OpenAiModelInfo getOpenAiModelInfo() {
		OpenAiChatOptions openAiModelOptions = openAiChatModel.getOptions();

		return SystemInfoView.OpenAiModelInfo.builder()
			.model(openAiModelOptions.getModel())
			.reasoningEffort(openAiModelOptions.getReasoningEffort())
			.temperature(openAiModelOptions.getTemperature())
			.serviceTier(openAiModelOptions.getServiceTier())
			.build();
	}

	private SystemInfoView.GeminiModelInfo getGeminiModelInfo() {
		GoogleGenAiChatOptions geminiModelOptions = geminiChatModel.getOptions();

		return SystemInfoView.GeminiModelInfo.builder()
			.model(geminiModelOptions.getModel())
			.thinkingLevel(geminiModelOptions.getThinkingLevel() != null ? geminiModelOptions.getThinkingLevel().name() : null)
			.temperature(geminiModelOptions.getTemperature())
			.serviceTier(geminiModelOptions.getServiceTier() != null ? geminiModelOptions.getServiceTier().getValue() : null)
			.build();
	}

	private SystemInfoView.ConnectionPoolInfo getConnectionPoolInfo() {
		if (!(dataSource instanceof HikariDataSource hikari)) {
			return null;
		}

		HikariPoolMXBean pool = hikari.getHikariPoolMXBean();

		return SystemInfoView.ConnectionPoolInfo.builder()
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