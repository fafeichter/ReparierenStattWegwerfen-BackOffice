package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.MediaType.TEXT_HTML;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelAdDownloaderTests {

	private static final String AD_URL = "https://www.willhaben.at/iad/macbook-123";

	private final RestClient.Builder restClientBuilder = RestClient.builder();
	private final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
	private final ModelAdDownloader downloader = new ModelAdDownloader(restClientBuilder.build());

	@Test
	void downloadsTheAdAndStripsItToPlainText() {
		server.expect(requestTo(AD_URL))
			.andRespond(withSuccess("<html><script>x()</script><p>MacBook   Pro</p></html>", TEXT_HTML));

		ModelAdPlainText adPlainText = downloader.downloadAd(AD_URL);

		assertThat(adPlainText.text()).isEqualTo("<html> <p>MacBook Pro</p></html>");
		server.verify();
	}

	@Test
	void rejectsHostsThatAreNotAllowedWithoutCallingThem() {
		assertThatThrownBy(() -> downloader.downloadAd("https://evil.example.com/ad"))
			.isInstanceOf(DomainValidationException.class);
		server.verify();
	}
}