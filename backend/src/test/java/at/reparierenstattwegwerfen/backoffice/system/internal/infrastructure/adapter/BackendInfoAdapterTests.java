package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BackendInfoAdapterTests {

	private static BackendInfoAdapter adapter(String... profiles) {
		MockEnvironment environment = new MockEnvironment();
		environment.setActiveProfiles(profiles);
		return new BackendInfoAdapter(environment);
	}

	@Test
	void reportsTheActiveProfilesAndVersions() {
		SystemInfoDetails.SpringInfo info = adapter("dev", "test-data").getSpringInfo();

		assertThat(info.getActiveProfiles()).containsExactly("dev", "test-data");
		assertThat(info.getBootVersion()).isNotBlank();
		assertThat(info.getFrameworkVersion()).isNotBlank();
	}

	@Test
	void reportsTheJavaRuntime() {
		SystemInfoDetails.JavaInfo info = adapter().getJavaInfo();

		assertThat(info.getVersion()).isEqualTo(System.getProperty("java.version"));
		assertThat(info.getVendor()).isEqualTo(System.getProperty("java.vendor"));
		assertThat(info.getRuntimeName()).isEqualTo(System.getProperty("java.runtime.name"));
	}

	@Test
	void reportsTheOperatingSystem() {
		SystemInfoDetails.OsInfo info = adapter().getOsInfo();

		assertThat(info.getName()).isEqualTo(System.getProperty("os.name"));
		assertThat(info.getVersion()).isEqualTo(System.getProperty("os.version"));
		assertThat(info.getArch()).isEqualTo(System.getProperty("os.arch"));
	}

	@Test
	void runsOnProdDbAndDataOnlyWithProdProfileAndWithoutTestData() {
		assertThat(adapter("prod").isRunningOnProdDbAndData()).isTrue();
		assertThat(adapter("prod", "test-data").isRunningOnProdDbAndData()).isFalse();
		assertThat(adapter("dev").isRunningOnProdDbAndData()).isFalse();
		assertThat(adapter().isRunningOnProdDbAndData()).isFalse();
	}
}