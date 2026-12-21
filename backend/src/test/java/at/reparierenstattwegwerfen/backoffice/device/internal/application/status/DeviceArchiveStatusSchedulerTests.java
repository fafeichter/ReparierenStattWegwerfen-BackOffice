package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceArchiveStatusSchedulerTests {

	private final DeviceArchivalService archivalService = mock(DeviceArchivalService.class);
	private final DeviceArchiveStatusScheduler scheduler = new DeviceArchiveStatusScheduler(archivalService);

	@Test
	void delegatesTheDailyRunToTheArchivalService() {
		scheduler.archiveSoldDevices();

		verify(archivalService).archiveSoldDevices();
	}
}