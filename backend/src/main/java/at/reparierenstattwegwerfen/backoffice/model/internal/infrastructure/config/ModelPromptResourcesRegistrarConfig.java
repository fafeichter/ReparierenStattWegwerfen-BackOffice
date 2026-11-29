package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.config;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Configuration
@ImportRuntimeHints(ModelPromptResourcesRegistrarConfig.Registrar.class)
public class ModelPromptResourcesRegistrarConfig {

	static class Registrar implements RuntimeHintsRegistrar {
		@Override
		public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
			hints.resources().registerPattern("ai.prompts/model/**");
		}
	}
}