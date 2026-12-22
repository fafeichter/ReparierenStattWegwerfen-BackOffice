package at.reparierenstattwegwerfen.backoffice.promptengine;

import org.junit.jupiter.api.Test;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.MimeTypeUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class PromptDataTests {

	@Test
	void collectsTheGivenMedia() {
		Media html = new Media(MimeTypeUtils.TEXT_HTML, new ByteArrayResource("<p>a</p>".getBytes()));
		Media json = new Media(MimeTypeUtils.APPLICATION_JSON, new ByteArrayResource("{}".getBytes()));

		assertThat(PromptData.of(html, json).media()).containsExactly(html, json);
	}

	@Test
	void hasNoMediaWhenEmpty() {
		assertThat(PromptData.empty().media()).isEmpty();
	}

	@Test
	void providesNoDataWithoutAnyProvider() {
		assertThat(new NoOpPromptDataProvider().provide("anything")).isEqualTo(PromptData.empty());
	}
}