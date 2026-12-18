package at.reparierenstattwegwerfen.backoffice;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class ModularityTests {

	@Test
	void verifiesModularStructure() {
		ApplicationModules.of(BackofficeApplication.class)
			.verify();
	}
}