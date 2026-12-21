package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import org.junit.jupiter.api.Test;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class AiModelsInfoAdapterTests {

	private final OpenAiChatModel openAiChatModel = mock(OpenAiChatModel.class);
	private final GoogleGenAiChatModel geminiChatModel = mock(GoogleGenAiChatModel.class);
	private final AiModelsInfoAdapter adapter = new AiModelsInfoAdapter(openAiChatModel, geminiChatModel);

	@Test
	void reportsTheConfiguredModelOptions() {
		OpenAiChatOptions openAiOptions = mock(OpenAiChatOptions.class);
		when(openAiOptions.getModel()).thenReturn("gpt-5");
		when(openAiOptions.getReasoningEffort()).thenReturn("low");
		when(openAiOptions.getTemperature()).thenReturn(0.2);
		when(openAiOptions.getServiceTier()).thenReturn("flex");
		GoogleGenAiChatOptions geminiOptions = mock(GoogleGenAiChatOptions.class);
		when(geminiOptions.getModel()).thenReturn("gemini-3-pro");
		when(geminiOptions.getTemperature()).thenReturn(0.4);
		when(openAiChatModel.getOptions()).thenReturn(openAiOptions);
		when(geminiChatModel.getOptions()).thenReturn(geminiOptions);

		SystemInfoDetails.AiModelsInfo info = adapter.getAiModelsInfo();

		assertThat(info.getOpenAiModel()).isEqualTo(SystemInfoDetails.OpenAiModelInfo.builder()
			.model("gpt-5")
			.reasoningEffort("low")
			.temperature(0.2)
			.serviceTier("flex")
			.build());
		assertThat(info.getGeminiModel()).isEqualTo(SystemInfoDetails.GeminiModelInfo.builder()
			.model("gemini-3-pro")
			.temperature(0.4)
			.build());
	}
}