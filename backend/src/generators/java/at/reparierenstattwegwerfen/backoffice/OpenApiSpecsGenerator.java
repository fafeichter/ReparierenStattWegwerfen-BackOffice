package at.reparierenstattwegwerfen.backoffice;

import at.reparierenstattwegwerfen.backoffice.config.MockedOauth2ResourceServerConfig;
import at.reparierenstattwegwerfen.backoffice.config.TestcontainersConfiguration;
import org.mockito.Mockito;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.model.google.genai.autoconfigure.chat.GoogleGenAiChatAutoConfiguration;
import org.springframework.ai.model.google.genai.autoconfigure.embedding.GoogleGenAiEmbeddingConnectionAutoConfiguration;
import org.springframework.ai.model.google.genai.autoconfigure.embedding.GoogleGenAiTextEmbeddingAutoConfiguration;
import org.springframework.ai.model.google.genai.autoconfigure.image.GoogleGenAiImageAutoConfiguration;
import org.springframework.ai.model.google.genai.autoconfigure.image.GoogleGenAiImageConnectionAutoConfiguration;
import org.springframework.ai.model.openai.autoconfigure.*;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModuleIdentifier;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.InetAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.springdoc.core.utils.Constants.DEFAULT_API_DOCS_URL;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
@Configuration(proxyBeanMethods = false)
@Import({
	BackofficeApplication.class,
	TestcontainersConfiguration.class,
	MockedOauth2ResourceServerConfig.class
})
@EnableAutoConfiguration(exclude = {
	OpenAiModerationAutoConfiguration.class,
	OpenAiImageAutoConfiguration.class,
	OpenAiEmbeddingAutoConfiguration.class,
	OpenAiChatAutoConfiguration.class,
	OpenAiAudioTranscriptionAutoConfiguration.class,
	OpenAiAudioSpeechAutoConfiguration.class,
	OpenAiDecisionAutoConfiguration.class,
	GoogleGenAiChatAutoConfiguration.class,
	GoogleGenAiImageAutoConfiguration.class,
	GoogleGenAiEmbeddingConnectionAutoConfiguration.class,
	GoogleGenAiTextEmbeddingAutoConfiguration.class,
	GoogleGenAiImageConnectionAutoConfiguration.class
})
public class OpenApiSpecsGenerator {

	private static final List<String> MODULES_TO_IGNORE = List.of(
		"springsupport",
		"sharedkernel",
		"crossdomainevents",
		"promptengine",
		"databasemetrics"
	);

	static void main() throws Exception {
		List<String> modules = ApplicationModules.of(BackofficeApplication.class)
			.stream()
			.map(ApplicationModule::getIdentifier)
			.map(ApplicationModuleIdentifier::toString)
			.filter(module -> !MODULES_TO_IGNORE.contains(module))
			.toList();

		Path outputDirectory = Paths.get("build/openapi");
		Files.createDirectories(outputDirectory);

		try (ConfigurableApplicationContext context = SpringApplication.run(OpenApiSpecsGenerator.class,
			"--server.port=0"); HttpClient client = HttpClient.newHttpClient()) {
			int port = context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
			for (String module : modules) {
				HttpRequest request = HttpRequest.newBuilder(
						UriComponentsBuilder.newInstance()
							.scheme("http")
							.host(InetAddress.getLoopbackAddress().getHostAddress())
							.port(port)
							.path(DEFAULT_API_DOCS_URL + "/" + module)
							.build()
							.toUri())
					.GET()
					.build();

				HttpResponse<byte[]> openApiSpecsResponse = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
				if (openApiSpecsResponse.statusCode() != HttpStatus.OK.value()) {
					throw new IllegalStateException(
						"OpenAPI spec for module " + module + " returned HTTP " + openApiSpecsResponse.statusCode()
					);
				}

				Files.write(outputDirectory.resolve(module + ".json"), openApiSpecsResponse.body());
			}

		}

		System.exit(0);
	}

	@Bean
	OpenAiChatModel openAiChatModel() {
		return Mockito.mock(OpenAiChatModel.class);
	}

	@Bean
	GoogleGenAiChatModel googleGenAiChatModel() {
		return Mockito.mock(GoogleGenAiChatModel.class);
	}
}