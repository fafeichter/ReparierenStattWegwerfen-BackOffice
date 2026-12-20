package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 07.11.2026
 */
@Component
@RequiredArgsConstructor
public class SystemInfoAdapter implements SystemInfoPort {

	private final BackendInfoAdapter backendInfoAdapter;
	private final DatabaseInfoAdapter databaseInfoAdapter;
	private final AsyncEventsInfoAdapter asyncEventsInfoAdapter;
	private final WebSocketInfoAdapter webSocketInfoAdapter;
	private final AiModelsInfoAdapter aiModelsInfoAdapter;

	@Override
	public SystemInfoDetails getSystemInfo() {
		return SystemInfoDetails.builder()
			.spring(backendInfoAdapter.getSpringInfo())
			.javaInfo(backendInfoAdapter.getJavaInfo())
			.os(backendInfoAdapter.getOsInfo())
			.database(databaseInfoAdapter.getDatabaseInfo())
			.webSocket(webSocketInfoAdapter.getWebSocketInfo())
			.aiModels(aiModelsInfoAdapter.getAiModelsInfo())
			.asyncEvents(asyncEventsInfoAdapter.getAsyncEventsInfo())
			.build();
	}

	@Override
	public Boolean isRunningOnProdDbAndData() {
		return backendInfoAdapter.isRunningOnProdDbAndData();
	}
}