package at.reparierenstattwegwerfen.backoffice.system.internal.application.info;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class SystemInfoServiceTests {

	private final SystemInfoPort port = mock(SystemInfoPort.class);
	private final SystemInfoService service = new SystemInfoService(port);

	@Test
	void delegatesTheSystemInfoToThePort() {
		SystemInfoDetails details = SystemInfoDetails.builder().build();
		when(port.getSystemInfo()).thenReturn(details);

		assertThat(service.getSystemInfo()).isSameAs(details);
	}

	@Test
	void delegatesTheProdDataCheckToThePort() {
		when(port.isRunningOnProdDbAndData()).thenReturn(true);

		assertThat(service.isRunningOnProdDbAndData()).isTrue();
	}
}