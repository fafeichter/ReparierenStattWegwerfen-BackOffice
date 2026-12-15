package at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfoView;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoResponse;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface SystemInfoRestMapper {

	SystemInfoResponse toResponse(SystemInfoView systemInfo);

	SystemInfoResponse.SpringInfoResponse toResponse(SystemInfoView.SpringInfo springInfo);

	SystemInfoResponse.JavaInfoResponse toResponse(SystemInfoView.JavaInfo javaInfo);

	SystemInfoResponse.OsInfoResponse toResponse(SystemInfoView.OsInfo osInfo);

	SystemInfoResponse.DatabaseInfoResponse toResponse(SystemInfoView.DatabaseInfo databaseInfo);

	SystemInfoResponse.DatabaseInfoResponse.ConnectionPoolInfoResponse toResponse(
		SystemInfoView.ConnectionPoolInfo connectionPoolInfo);

	SystemInfoResponse.WebSocketInfoResponse toResponse(SystemInfoView.WebSocketInfo webSocketInfo);

	SystemInfoResponse.WebSocketInfoResponse.StompInfoResponse toResponse(SystemInfoView.StompInfo stompInfo);

	SystemInfoResponse.AiModelsInfoResponse toResponse(SystemInfoView.AiModelsInfo aiModelsInfo);

	SystemInfoResponse.AiModelsInfoResponse.OpenAiModelInfoResponse toResponse(
		SystemInfoView.OpenAiModelInfo openAiModelInfo);

	SystemInfoResponse.AiModelsInfoResponse.GeminiModelInfoResponse toResponse(
		SystemInfoView.GeminiModelInfo geminiModelInfo);
}