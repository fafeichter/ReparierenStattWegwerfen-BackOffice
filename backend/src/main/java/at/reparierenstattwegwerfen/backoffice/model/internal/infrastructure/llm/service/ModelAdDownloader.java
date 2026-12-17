package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Component
@EnableConfigurationProperties(ModelAdDownloadProperties.class)
public class ModelAdDownloader {

	private static final Set<Integer> REDIRECT_STATUSES = Set.of(301, 302, 303, 307, 308);

	private final ModelAdDownloadProperties properties;
	private final ModelAdUrlGuard guard;
	private final HttpClient httpClient;

	@Autowired
	public ModelAdDownloader(ModelAdDownloadProperties properties) {
		this(properties, new ModelAdUrlGuard(properties.allowedHosts()), HttpClient.newBuilder()
			.connectTimeout(properties.connectTimeout())
			.followRedirects(HttpClient.Redirect.NEVER)
			.build());
	}

	ModelAdDownloader(ModelAdDownloadProperties properties, ModelAdUrlGuard guard, HttpClient httpClient) {
		this.properties = properties;
		this.guard = guard;
		this.httpClient = httpClient;
	}

	public ModelAdPlainText downloadAd(String adUrl) {
		URI uri = guard.check(adUrl);

		for (int redirects = 0; redirects <= properties.maxRedirects(); redirects++) {
			URI current = uri;
			HttpResponse<InputStream> response = send(current);
			int status = response.statusCode();

			if (REDIRECT_STATUSES.contains(status)) {
				closeQuietly(response.body());
				String location = response.headers().firstValue("Location")
					.orElseThrow(() -> new AdDownloadException("Redirect without Location header from " + current.getHost()));
				uri = guard.check(current.resolve(location));
				continue;
			}
			if (status < 200 || status >= 300) {
				closeQuietly(response.body());
				throw new AdDownloadException("Ad page returned HTTP " + status);
			}

			return new ModelAdPlainText(readLimited(response));
		}

		throw new AdDownloadException("Too many redirects while loading the ad");
	}

	private HttpResponse<InputStream> send(URI uri) {
		HttpRequest request = HttpRequest.newBuilder(uri)
			.timeout(properties.readTimeout())
			.header("Accept", MediaType.TEXT_HTML_VALUE)
			.GET()
			.build();
		try {
			return httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
		} catch (IOException exception) {
			throw new AdDownloadException("Could not load the ad from " + uri.getHost(), exception);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new AdDownloadException("Interrupted while loading the ad", exception);
		}
	}

	private String readLimited(HttpResponse<InputStream> response) {
		long maxBytes = properties.maxBodySize().toBytes();
		long declaredLength = response.headers().firstValueAsLong("Content-Length").orElse(-1);
		if (declaredLength > maxBytes) {
			closeQuietly(response.body());
			throw new AdDownloadException("Ad page is larger than " + properties.maxBodySize());
		}

		try (InputStream body = response.body()) {
			byte[] bytes = body.readNBytes(Math.toIntExact(maxBytes + 1));
			if (bytes.length > maxBytes) {
				throw new AdDownloadException("Ad page is larger than " + properties.maxBodySize());
			}
			return new String(bytes, charsetOf(response));
		} catch (IOException exception) {
			throw new UncheckedIOException("Could not read the ad page", exception);
		}
	}

	private static Charset charsetOf(HttpResponse<?> response) {
		Optional<String> contentType = response.headers().firstValue("Content-Type");
		try {
			return contentType
				.map(MediaType::parseMediaType)
				.map(MediaType::getCharset)
				.orElse(StandardCharsets.UTF_8);
		} catch (RuntimeException exception) {
			return StandardCharsets.UTF_8;
		}
	}

	private static void closeQuietly(InputStream body) {
		try {
			body.close();
		} catch (IOException exception) {
			throw new UncheckedIOException("Could not close the ad response", exception);
		}
	}

	static class AdDownloadException extends DomainValidationException {

		AdDownloadException(String message) {
			super(message);
		}

		AdDownloadException(String message, Throwable cause) {
			super(message);
			initCause(cause);
		}
	}
}