package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.systeminfo;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfo;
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
	public SystemInfo getSystemInfo() {
		return SystemInfo.builder()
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
		boolean isRunningInProductionSystem = environment.matchesProfiles("prod");
		boolean isRunningWithTestData = environment.matchesProfiles("test-data");
		return isRunningInProductionSystem && !isRunningWithTestData;
	}

	private SystemInfo.SpringInfo getSpringInfo() {
		return SystemInfo.SpringInfo.builder()
			.bootVersion(SpringBootVersion.getVersion())
			.frameworkVersion(SpringVersion.getVersion())
			.activeProfiles(environment.getActiveProfiles())
			.build();
	}

	private SystemInfo.JavaInfo getJavaInfo() {
		return SystemInfo.JavaInfo.builder()
			.version(System.getProperty("java.version"))
			.vendor(System.getProperty("java.vendor"))
			.runtimeName(System.getProperty("java.runtime.name"))
			.build();
	}

	private SystemInfo.OsInfo getOsInfo() {
		return SystemInfo.OsInfo.builder()
			.name(System.getProperty("os.name"))
			.version(System.getProperty("os.version"))
			.arch(System.getProperty("os.arch"))
			.build();
	}

	private SystemInfo.DatabaseInfo getDatabaseInfo() {
		SystemInfo.ConnectionPoolInfo connectionPoolInfo = getConnectionPoolInfo();
		return SystemInfo.DatabaseInfo.builder()
			.name(cachedDatabaseName)
			.url(cachedDatabaseUrl)
			.version(cachedDatabaseVersion)
			.connectionPool(connectionPoolInfo)
			.build();
	}

	private SystemInfo.WebSocketInfo getWebSocketInfo() {
		SystemInfo.StompInfo stompInfo = SystemInfo.StompInfo.builder()
			.activeSessions(Objects.requireNonNull(webSocketStats.getWebSocketSessionStats()).getWebSocketSessions())
			.userSessions(getUserSessions())
			.subscribedTopics(getSubscribedTopics())
			.build();

		return SystemInfo.WebSocketInfo.builder().stomp(stompInfo).build();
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
				u -> u.getSessions().stream()
					.map(SimpSession::getId)
					.collect(Collectors.toList()),
				(a, b) -> a,
				TreeMap::new));
	}

	private SystemInfo.AiModelsInfo getAiModelsInfo() {
		SystemInfo.OpenAiModelInfo openAiModelInfo = getOpenAiModelInfo();
		SystemInfo.GeminiModelInfo geminiModelInfo = getGeminiModelInfo();

		return SystemInfo.AiModelsInfo.builder().openAiModel(openAiModelInfo).geminiModel(geminiModelInfo).build();
	}

	private SystemInfo.OpenAiModelInfo getOpenAiModelInfo() {
		OpenAiChatOptions openAiModelOptions = openAiChatModel.getOptions();

		return SystemInfo.OpenAiModelInfo.builder()
			.model(openAiModelOptions.getModel())
			.reasoningEffort(openAiModelOptions.getReasoningEffort())
			.temperature(openAiModelOptions.getTemperature())
			.serviceTier(openAiModelOptions.getServiceTier())
			.build();
	}

	private SystemInfo.GeminiModelInfo getGeminiModelInfo() {
		GoogleGenAiChatOptions geminiModelOptions = geminiChatModel.getOptions();

		return SystemInfo.GeminiModelInfo.builder()
			.model(geminiModelOptions.getModel())
			.thinkingLevel(geminiModelOptions.getThinkingLevel() != null ? geminiModelOptions.getThinkingLevel().name() : null)
			.temperature(geminiModelOptions.getTemperature())
			.serviceTier(geminiModelOptions.getServiceTier() != null ? geminiModelOptions.getServiceTier().getValue() : null)
			.build();
	}

	private SystemInfo.ConnectionPoolInfo getConnectionPoolInfo() {
		if (!(dataSource instanceof HikariDataSource hikari)) {
			return null;
		}

		HikariPoolMXBean pool = hikari.getHikariPoolMXBean();

		return SystemInfo.ConnectionPoolInfo.builder()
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