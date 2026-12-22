package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class SystemInfoAdapterTests {

	private final BackendInfoAdapter backendInfoAdapter = mock(BackendInfoAdapter.class);
	private final DatabaseInfoAdapter databaseInfoAdapter = mock(DatabaseInfoAdapter.class);
	private final AsyncEventsInfoAdapter asyncEventsInfoAdapter = mock(AsyncEventsInfoAdapter.class);
	private final WebSocketInfoAdapter webSocketInfoAdapter = mock(WebSocketInfoAdapter.class);
	private final AiModelsInfoAdapter aiModelsInfoAdapter = mock(AiModelsInfoAdapter.class);
	private final SystemInfoAdapter adapter = new SystemInfoAdapter(backendInfoAdapter, databaseInfoAdapter,
		asyncEventsInfoAdapter, webSocketInfoAdapter, aiModelsInfoAdapter);

	@Test
	void assemblesTheSystemInfoFromAllInfoAdapters() {
		SystemInfoDetails.SpringInfo spring = SystemInfoDetails.SpringInfo.builder().bootVersion("4.2.0").build();
		SystemInfoDetails.JavaInfo javaInfo = SystemInfoDetails.JavaInfo.builder().version("25").build();
		SystemInfoDetails.OsInfo os = SystemInfoDetails.OsInfo.builder().name("Linux").build();
		SystemInfoDetails.DatabaseInfo database = SystemInfoDetails.DatabaseInfo.builder().name("MySQL").build();
		SystemInfoDetails.WebSocketInfo webSocket = SystemInfoDetails.WebSocketInfo.builder().build();
		SystemInfoDetails.AiModelsInfo aiModels = SystemInfoDetails.AiModelsInfo.builder().build();
		SystemInfoDetails.AsyncEventsInfo asyncEvents = SystemInfoDetails.AsyncEventsInfo.builder().build();
		when(backendInfoAdapter.getSpringInfo()).thenReturn(spring);
		when(backendInfoAdapter.getJavaInfo()).thenReturn(javaInfo);
		when(backendInfoAdapter.getOsInfo()).thenReturn(os);
		when(databaseInfoAdapter.getDatabaseInfo()).thenReturn(database);
		when(webSocketInfoAdapter.getWebSocketInfo()).thenReturn(webSocket);
		when(aiModelsInfoAdapter.getAiModelsInfo()).thenReturn(aiModels);
		when(asyncEventsInfoAdapter.getAsyncEventsInfo()).thenReturn(asyncEvents);

		SystemInfoDetails details = adapter.getSystemInfo();

		assertThat(details.getSpring()).isSameAs(spring);
		assertThat(details.getJavaInfo()).isSameAs(javaInfo);
		assertThat(details.getOs()).isSameAs(os);
		assertThat(details.getDatabase()).isSameAs(database);
		assertThat(details.getWebSocket()).isSameAs(webSocket);
		assertThat(details.getAiModels()).isSameAs(aiModels);
		assertThat(details.getAsyncEvents()).isSameAs(asyncEvents);
	}

	@Test
	void delegatesTheProductionDataCheckToTheBackendInfo() {
		when(backendInfoAdapter.isRunningOnProdDbAndData()).thenReturn(true);

		assertThat(adapter.isRunningOnProdDbAndData()).isTrue();
	}
}