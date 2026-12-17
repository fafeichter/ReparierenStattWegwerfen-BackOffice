package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Component
@RequiredArgsConstructor
public class ModelAdDownloader {

	@Qualifier("modelAdDownloaderRestClient")
	private final RestClient restClient;

	public ModelAdPlainText downloadAd(String adUrl) {
		String rawHtml = restClient
			.get()
			.uri(ModelAdUrlGuard.check(adUrl))
			.retrieve()
			.body(String.class);

		return new ModelAdPlainText(rawHtml);
	}
}