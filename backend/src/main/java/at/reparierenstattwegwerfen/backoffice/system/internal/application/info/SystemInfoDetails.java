package at.reparierenstattwegwerfen.backoffice.system.internal.application.info;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class SystemInfoDetails {
	SpringInfo spring;
	JavaInfo javaInfo;
	OsInfo os;
	DatabaseInfo database;
	WebSocketInfo webSocket;
	AiModelsInfo aiModels;
	AsyncEventsInfo asyncEvents;

	@Value
	@Builder
	public static class SpringInfo {
		String bootVersion;
		String frameworkVersion;
		String[] activeProfiles;
	}

	@Value
	@Builder
	public static class JavaInfo {
		String version;
		String vendor;
		String runtimeName;
	}

	@Value
	@Builder
	public static class OsInfo {
		String name;
		String version;
		String arch;
	}

	@Value
	@Builder
	public static class DatabaseInfo {
		String name;
		String url;
		String version;
		String isolationLevel;
		Integer batchFetchSize;
		ConnectionPoolInfo connectionPool;
	}

	@Value
	@Builder
	public static class ConnectionPoolInfo {
		Integer maximumPoolSize;
		Integer minimumIdle;
		Long idleTimeout;
		Long maxLifetime;
		Long connectionTimeout;
		Long leakDetectionThreshold;
		Long initializationFailTimeout;
		Integer activeConnections;
		Integer idleConnections;
		Integer totalConnections;
	}

	@Value
	@Builder
	public static class WebSocketInfo {
		StompInfo stomp;
	}

	@Value
	@Builder
	public static class StompInfo {
		Integer activeSessions;
		Map<String, List<String>> userSessions;
		Map<String, Long> subscribedTopics;
	}

	@Value
	@Builder
	public static class AsyncEventsInfo {
		String completionMode;
		Boolean republishOutstandingEventsOnRestart;
		AsyncEventsRetryInfo retry;
		CompletedEventsCleanupInfo completedEventsCleanup;
	}

	@Value
	@Builder
	public static class AsyncEventsRetryInfo {
		Integer limit;
		Long intervalMinutes;
	}

	@Value
	@Builder
	public static class CompletedEventsCleanupInfo {
		Long deleteAfterDays;
		String schedule;
	}

	@Value
	@Builder
	public static class AiModelsInfo {
		OpenAiModelInfo openAiModel;
		GeminiModelInfo geminiModel;
	}

	@Value
	@Builder
	public static class OpenAiModelInfo {
		String model;
		String reasoningEffort;
		Double temperature;
		String serviceTier;
	}

	@Value
	@Builder
	public static class GeminiModelInfo {
		String model;
		String thinkingLevel;
		Double temperature;
		String serviceTier;
	}
}