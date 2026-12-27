package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Data
@Builder
public class SystemInfoResponse {
	private SpringInfoResponse spring;
	@JsonProperty("java")
	private JavaInfoResponse javaInfo; // can not be named "java" because of Lombok
	private OsInfoResponse os;
	private DatabaseInfoResponse database;
	private WebSocketInfoResponse webSocket;
	private AiModelsInfoResponse aiModels;
	private AsyncEventsInfoResponse asyncEvents;

	@Data
	@Builder
	public static class SpringInfoResponse {
		private String bootVersion;
		private String frameworkVersion;
		private String[] activeProfiles;
	}

	@Data
	@Builder
	public static class JavaInfoResponse {
		private String version;
		private String vendor;
		private String runtimeName;
	}

	@Data
	@Builder
	public static class OsInfoResponse {
		private String name;
		private String version;
		private String arch;
	}

	@Data
	@Builder
	public static class DatabaseInfoResponse {
		private String name;
		private String url;
		private String version;
		private String isolationLevel;
		private Integer batchFetchSize;
		private ConnectionPoolInfoResponse connectionPool;

		@Data
		@Builder
		public static class ConnectionPoolInfoResponse {
			private Integer maximumPoolSize;
			private Integer minimumIdle;
			private Long idleTimeout;
			private Long maxLifetime;
			private Long connectionTimeout;
			private Long leakDetectionThreshold;
			private Long initializationFailTimeout;

			private Integer activeConnections;
			private Integer idleConnections;
			private Integer totalConnections;
		}
	}

	@Data
	@Builder
	public static class WebSocketInfoResponse {
		private StompInfoResponse stomp;

		@Data
		@Builder
		public static class StompInfoResponse {
			private Integer activeSessions;
			private Map<String, List<String>> userSessions;
			private Map<String, Long> subscribedTopics;
		}
	}

	@Data
	@Builder
	public static class AsyncEventsInfoResponse {
		private String completionMode;
		private Boolean republishOutstandingEventsOnRestart;
		private RetryInfoResponse retry;
		private CompletedEventsCleanupInfoResponse completedEventsCleanup;

		@Data
		@Builder
		public static class RetryInfoResponse {
			private Integer limit;
			private Long intervalMinutes;
		}

		@Data
		@Builder
		public static class CompletedEventsCleanupInfoResponse {
			private Long deleteAfterDays;
			private String schedule;
		}
	}

	@Data
	@Builder
	public static class AiModelsInfoResponse {
		private OpenAiModelInfoResponse openAiModel;
		private GeminiModelInfoResponse geminiModel;

		@Data
		@Builder
		public static class OpenAiModelInfoResponse {
			private String model;
			private String reasoningEffort;
			private Double temperature;
			private String serviceTier;
		}

		@Data
		@Builder
		public static class GeminiModelInfoResponse {
			private String model;
			private String thinkingLevel;
			private Double temperature;
			private String serviceTier;
		}
	}
}