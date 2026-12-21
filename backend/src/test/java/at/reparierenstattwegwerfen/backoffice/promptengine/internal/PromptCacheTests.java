package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.ResourceLoader;

import java.io.UncheckedIOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class PromptCacheTests {

	private static final String LOCATION = "classpath:test.prompts/sample-prompt.txt";

	private final ResourceLoader resourceLoader = spy(new DefaultResourceLoader());
	private final PromptCache promptCache = new PromptCache(resourceLoader);

	@Test
	void loadsThePromptFromTheGivenLocation() {
		assertThat(promptCache.loadPrompt(LOCATION)).isEqualTo("Extract the data from the advertisement");
	}

	@Test
	void readsTheSameLocationOnlyOnce() {
		String first = promptCache.loadPrompt(LOCATION);
		String second = promptCache.loadPrompt(LOCATION);

		assertThat(second).isSameAs(first);
		verify(resourceLoader, times(1)).getResource(LOCATION);
	}

	@Test
	void failsForAMissingPrompt() {
		assertThatThrownBy(() -> promptCache.loadPrompt("classpath:test.prompts/missing.txt"))
			.isInstanceOf(UncheckedIOException.class)
			.hasMessageContaining("Cannot load prompt classpath:test.prompts/missing.txt");
	}
}