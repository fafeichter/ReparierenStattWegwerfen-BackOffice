package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.config;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Configuration
@ImportRuntimeHints(BusinessPartnerPromptResourcesRegistrarConfig.Registrar.class)
public class BusinessPartnerPromptResourcesRegistrarConfig {

	static class Registrar implements RuntimeHintsRegistrar {
		@Override
		public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
			hints.resources().registerPattern("ai.prompts/businesspartner/**");
		}
	}
}