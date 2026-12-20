package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.SpringVersion;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Component
@RequiredArgsConstructor
public class BackendInfoAdapter {

	private static final String PROD_PROFILE = "prod";
	private static final String TEST_DATA_PROFILE = "test-data";

	private final Environment environment;

	SystemInfoDetails.SpringInfo getSpringInfo() {
		return SystemInfoDetails.SpringInfo.builder()
			.bootVersion(SpringBootVersion.getVersion())
			.frameworkVersion(SpringVersion.getVersion())
			.activeProfiles(environment.getActiveProfiles())
			.build();
	}

	SystemInfoDetails.JavaInfo getJavaInfo() {
		return SystemInfoDetails.JavaInfo.builder()
			.version(System.getProperty("java.version"))
			.vendor(System.getProperty("java.vendor"))
			.runtimeName(System.getProperty("java.runtime.name"))
			.build();
	}

	SystemInfoDetails.OsInfo getOsInfo() {
		return SystemInfoDetails.OsInfo.builder()
			.name(System.getProperty("os.name"))
			.version(System.getProperty("os.version"))
			.arch(System.getProperty("os.arch"))
			.build();
	}

	Boolean isRunningOnProdDbAndData() {
		boolean isRunningInProductionSystem = environment.matchesProfiles(PROD_PROFILE);
		boolean isRunningWithTestData = environment.matchesProfiles(TEST_DATA_PROFILE);

		return isRunningInProductionSystem && !isRunningWithTestData;
	}
}