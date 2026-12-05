package at.reparierenstattwegwerfen.backoffice.promptengine;

import org.springframework.ai.content.Media;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
public record PromptData(List<Media> media) {

	public static PromptData of(Media... media) {
		return new PromptData(List.of(media));
	}

	public static PromptData empty() {
		return new PromptData(List.of());
	}
}