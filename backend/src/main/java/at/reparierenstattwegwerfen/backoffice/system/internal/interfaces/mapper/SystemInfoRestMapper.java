package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.SystemInfoResponse;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface SystemInfoRestMapper {

	SystemInfoResponse toResponse(SystemInfoDetails systemInfo);

	SystemInfoResponse.SpringInfoResponse toResponse(SystemInfoDetails.SpringInfo springInfo);

	SystemInfoResponse.JavaInfoResponse toResponse(SystemInfoDetails.JavaInfo javaInfo);

	SystemInfoResponse.OsInfoResponse toResponse(SystemInfoDetails.OsInfo osInfo);

	SystemInfoResponse.DatabaseInfoResponse toResponse(SystemInfoDetails.DatabaseInfo databaseInfo);

	SystemInfoResponse.DatabaseInfoResponse.ConnectionPoolInfoResponse toResponse(
		SystemInfoDetails.ConnectionPoolInfo connectionPoolInfo);

	SystemInfoResponse.WebSocketInfoResponse toResponse(SystemInfoDetails.WebSocketInfo webSocketInfo);

	SystemInfoResponse.WebSocketInfoResponse.StompInfoResponse toResponse(SystemInfoDetails.StompInfo stompInfo);

	SystemInfoResponse.AiModelsInfoResponse toResponse(SystemInfoDetails.AiModelsInfo aiModelsInfo);

	SystemInfoResponse.AsyncEventsInfoResponse toResponse(SystemInfoDetails.AsyncEventsInfo asyncEventsInfo);

	SystemInfoResponse.AsyncEventsInfoResponse.RetryInfoResponse toResponse(
		SystemInfoDetails.AsyncEventsRetryInfo retryInfo);

	SystemInfoResponse.AsyncEventsInfoResponse.CompletedEventsCleanupInfoResponse toResponse(
		SystemInfoDetails.CompletedEventsCleanupInfo completedEventsCleanupInfo);

	SystemInfoResponse.AiModelsInfoResponse.OpenAiModelInfoResponse toResponse(
		SystemInfoDetails.OpenAiModelInfo openAiModelInfo);

	SystemInfoResponse.AiModelsInfoResponse.GeminiModelInfoResponse toResponse(
		SystemInfoDetails.GeminiModelInfo geminiModelInfo);
}