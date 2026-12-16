package at.reparierenstattwegwerfen.backoffice;

import at.reparierenstattwegwerfen.backoffice.config.MockAiModels;
import at.reparierenstattwegwerfen.backoffice.config.MockedOauth2ResourceServerConfig;
import at.reparierenstattwegwerfen.backoffice.config.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModuleIdentifier;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.springdoc.core.utils.Constants.DEFAULT_API_DOCS_URL;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author Fabian Feichter
 * @since 09.06.2026
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({
	TestcontainersConfiguration.class,
	MockedOauth2ResourceServerConfig.class
})
@MockAiModels
@Tag("openapi")
public class OpenApiSpecsGeneratorTests {
	private static final List<String> MODULES_TO_IGNORE = List.of(
		"springsupport",
		"sharedkernel",
		"crossdomainevent",
		"promptengine",
		"databasemetrics"
	);

	@Autowired
	private MockMvc mockMvc;

	@Test
	void generateOpenApiSpecs() throws Exception {
		List<String> modules = ApplicationModules.of(BackofficeApplication.class)
			.stream()
			.map(ApplicationModule::getIdentifier)
			.map(ApplicationModuleIdentifier::toString)
			.filter(module -> !MODULES_TO_IGNORE.contains(module))
			.toList();

		Path directory = Paths.get("build/openapi");
		Files.createDirectories(directory);

		for (String module : modules) {
			mockMvc.perform(get(DEFAULT_API_DOCS_URL + "/" + module))
				.andExpect(status().isOk())
				.andDo(result -> {
					Path openApiFile = directory.resolve(module + ".json");
					Files.write(openApiFile, result.getResponse().getContentAsByteArray());
				});
		}
	}
}