package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.llm;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * @author Fabian Feichter
 * @since 05.11.2026
 */
@Configuration
public class ChatClientsConfig {

	@Bean
	@Primary
	ChatClient openAiChatClient(OpenAiChatModel openAiChatModel) {
		return ChatClient.create(openAiChatModel);
	}

	@Bean
	ChatClient geminiChatClient(GoogleGenAiChatModel geminiChatModel) {
		return ChatClient.create(geminiChatModel);
	}
}