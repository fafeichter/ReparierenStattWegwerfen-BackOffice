package at.reparierenstattwegwerfen.backoffice.application.internal.domain;

import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoDto;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoDto.*;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoDto.AiModelsInfo.GeminiModelInfo;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoDto.AiModelsInfo.OpenAiModelInfo;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoDto.DatabaseInfo.ConnectionPoolInfo;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoDto.DatabaseInfo.ConnectionPoolInfo.ConnectionPoolInfoBuilder;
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
import org.springframework.stereotype.Service;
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
@Service
@RequiredArgsConstructor
public class SystemInfoService {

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

	public SystemInfoDto getSystemInfo() {
		return SystemInfoDto.builder()
			.spring(getSpringInfo())
			.javaInfo(getJavaInfo())
			.os(getOsInfo())
			.database(getDatabaseInfo())
			.webSocket(getWebSocketInfo())
			.aiModels(getAiModelsInfo())
			.build();
	}

	public Boolean isRunningOnProdDbAndData() {
		boolean isRunningInProductionSystem = environment.matchesProfiles("prod");
		boolean isRunningWithTestData = environment.matchesProfiles("test-data");
		return isRunningInProductionSystem && !isRunningWithTestData;
	}

	private SpringInfo getSpringInfo() {
		return SpringInfo.builder()
			.bootVersion(SpringBootVersion.getVersion())
			.frameworkVersion(SpringVersion.getVersion())
			.activeProfiles(environment.getActiveProfiles())
			.build();
	}

	private JavaInfo getJavaInfo() {
		return JavaInfo.builder()
			.version(System.getProperty("java.version"))
			.vendor(System.getProperty("java.vendor"))
			.runtimeName(System.getProperty("java.runtime.name"))
			.build();
	}

	private OsInfo getOsInfo() {
		return OsInfo.builder()
			.name(System.getProperty("os.name"))
			.version(System.getProperty("os.version"))
			.arch(System.getProperty("os.arch"))
			.build();
	}

	private DatabaseInfo getDatabaseInfo() {
		ConnectionPoolInfo connectionPoolInfo = getConnectionPoolInfo();
		return DatabaseInfo.builder()
			.name(cachedDatabaseName)
			.version(cachedDatabaseVersion)
			.url(cachedDatabaseUrl)
			.connectionPool(connectionPoolInfo)
			.build();
	}

	private WebSocketInfo getWebSocketInfo() {
		WebSocketInfo.StompInfo stompInfo = WebSocketInfo.StompInfo.builder()
			.activeSessions(Objects.requireNonNull(webSocketStats.getWebSocketSessionStats()).getWebSocketSessions())
			.userSessions(getUserSessions())
			.subscribedTopics(getSubscribedTopics())
			.build();

		return WebSocketInfo.builder()
			.stomp(stompInfo)
			.build();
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

	private AiModelsInfo getAiModelsInfo() {
		OpenAiModelInfo openAiModelInfo = getOpenAiModelInfo();
		GeminiModelInfo geminiModelInfo = getGeminiModelInfo();

		return AiModelsInfo.builder()
			.openAiModel(openAiModelInfo)
			.geminiModel(geminiModelInfo)
			.build();
	}

	private OpenAiModelInfo getOpenAiModelInfo() {
		OpenAiChatOptions openAiModelOptions = openAiChatModel.getOptions();

		return OpenAiModelInfo.builder()
			.model(openAiModelOptions.getModel())
			.reasoningEffort(openAiModelOptions.getReasoningEffort())
			.temperature(openAiModelOptions.getTemperature())
			.serviceTier(openAiModelOptions.getServiceTier())
			.build();
	}

	private GeminiModelInfo getGeminiModelInfo() {
		GoogleGenAiChatOptions geminiModelOptions = geminiChatModel.getOptions();

		return GeminiModelInfo.builder()
			.model(geminiModelOptions.getModel())
			.thinkingLevel(geminiModelOptions.getThinkingLevel() != null ? geminiModelOptions.getThinkingLevel().name() : null)
			.serviceTier(geminiModelOptions.getServiceTier() != null ? geminiModelOptions.getServiceTier().getValue() : null)
			.temperature(geminiModelOptions.getTemperature())
			.build();
	}

	private ConnectionPoolInfo getConnectionPoolInfo() {
		if (!(dataSource instanceof HikariDataSource hikari)) {
			return null;
		}

		HikariPoolMXBean pool = hikari.getHikariPoolMXBean();
		ConnectionPoolInfoBuilder builder = ConnectionPoolInfo.builder()
			.maximumPoolSize(hikari.getMaximumPoolSize())
			.minimumIdle(hikari.getMinimumIdle())
			.idleTimeout(hikari.getIdleTimeout())
			.maxLifetime(hikari.getMaxLifetime())
			.connectionTimeout(hikari.getConnectionTimeout())
			.leakDetectionThreshold(hikari.getLeakDetectionThreshold())
			.activeConnections(pool.getActiveConnections())
			.idleConnections(pool.getIdleConnections())
			.totalConnections(pool.getTotalConnections());

		return builder.build();
	}
}