package at.reparierenstattwegwerfen.backoffice;

import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public class ModulithDocumentationGenerator {

	static void main() {
		new Documenter(ApplicationModules.of(BackofficeApplication.class))
			.writeModulesAsPlantUml();
	}
}