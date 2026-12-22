package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelAdPlainTextTests {

	@Test
	void removesScriptsStylesAndPageChromeWithTheirContent() {
		ModelAdPlainText text = new ModelAdPlainText("<html><SCRIPT>var a = 1;</SCRIPT><style>p { color: red }</style>"
			+ "<header>Menu</header><p>MacBook Pro</p><footer>Imprint</footer></html>");

		assertThat(text.text()).isEqualTo("<html> <p>MacBook Pro</p> </html>");
	}

	@Test
	void replacesHtmlEntitiesWithSpaces() {
		ModelAdPlainText text = new ModelAdPlainText("Price&nbsp;&amp;&nbsp;shipping &lt;b&gt; &quot;new&quot; &#39;");

		assertThat(text.text()).isEqualTo("Price shipping b new");
	}

	@Test
	void collapsesWhitespaceAndTrims() {
		ModelAdPlainText text = new ModelAdPlainText("  Line one\n\n\tLine   two \r\n ");

		assertThat(text.text()).isEqualTo("Line one Line two");
	}

	@Test
	void keepsPlainTextUntouched() {
		assertThat(new ModelAdPlainText("MacBook Air M2 8 GB").text()).isEqualTo("MacBook Air M2 8 GB");
	}
}