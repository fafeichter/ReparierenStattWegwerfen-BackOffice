package at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfo;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoResponse;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface SystemInfoRestMapper {

	SystemInfoResponse toResponse(SystemInfo systemInfo);

	SystemInfoResponse.SpringInfoResponse toResponse(SystemInfo.SpringInfo springInfo);

	SystemInfoResponse.JavaInfoResponse toResponse(SystemInfo.JavaInfo javaInfo);

	SystemInfoResponse.OsInfoResponse toResponse(SystemInfo.OsInfo osInfo);

	SystemInfoResponse.DatabaseInfoResponse toResponse(SystemInfo.DatabaseInfo databaseInfo);

	SystemInfoResponse.DatabaseInfoResponse.ConnectionPoolInfoResponse toResponse(
		SystemInfo.ConnectionPoolInfo connectionPoolInfo);

	SystemInfoResponse.WebSocketInfoResponse toResponse(SystemInfo.WebSocketInfo webSocketInfo);

	SystemInfoResponse.WebSocketInfoResponse.StompInfoResponse toResponse(SystemInfo.StompInfo stompInfo);

	SystemInfoResponse.AiModelsInfoResponse toResponse(SystemInfo.AiModelsInfo aiModelsInfo);

	SystemInfoResponse.AiModelsInfoResponse.OpenAiModelInfoResponse toResponse(
		SystemInfo.OpenAiModelInfo openAiModelInfo);

	SystemInfoResponse.AiModelsInfoResponse.GeminiModelInfoResponse toResponse(
		SystemInfo.GeminiModelInfo geminiModelInfo);
}