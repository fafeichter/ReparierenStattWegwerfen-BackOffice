package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * @author Fabian Feichter
 * @since 06.12.2026
 */
@Component
@RequiredArgsConstructor
public class PromptCache {

	private final ResourceLoader resourceLoader;
	private final Map<String, String> promptCache = new ConcurrentHashMap<>();

	public String loadPrompt(String location) {
		return promptCache.computeIfAbsent(location, loc -> {
			try {
				return resourceLoader.getResource(loc).getContentAsString(UTF_8);
			} catch (IOException exception) {
				throw new UncheckedIOException("Cannot load prompt " + loc, exception);
			}
		});
	}
}