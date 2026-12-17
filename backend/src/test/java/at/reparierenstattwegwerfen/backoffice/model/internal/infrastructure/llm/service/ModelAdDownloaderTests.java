package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.util.unit.DataSize;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class ModelAdDownloaderTests {

	private HttpServer server;
	private String baseUrl;

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/ok", exchange -> respond(exchange, 200, "<html><body>MacBook Air M2</body></html>"));
		server.createContext("/big", exchange -> respond(exchange, 200, "x".repeat(2048)));
		server.createContext("/error", exchange -> respond(exchange, 500, "boom"));
		server.createContext("/redirect-internal", exchange -> {
			exchange.getResponseHeaders().add("Location", "http://169.254.169.254/latest/meta-data/");
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});
		server.createContext("/redirect-loop", exchange -> {
			exchange.getResponseHeaders().add("Location", "/redirect-loop");
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});
		server.start();
		baseUrl = "http://localhost:" + server.getAddress().getPort();
	}

	@AfterEach
	void stopServer() {
		server.stop(0);
	}

	private static void respond(com.sun.net.httpserver.HttpExchange exchange, int status, String body)
		throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(bytes);
		}
	}

	private ModelAdDownloader downloader(DataSize maxBodySize) {
		ModelAdDownloadProperties properties = new ModelAdDownloadProperties(List.of("localhost"),
			Duration.ofSeconds(2), Duration.ofSeconds(2), maxBodySize, 2);
		ModelAdUrlGuard guard = new ModelAdUrlGuard(properties.allowedHosts(), host -> {
			if (host.equals("localhost")) {
				return new InetAddress[]{InetAddress.getByName("93.184.216.34")};
			}
			return InetAddress.getAllByName(host);
		}) {
			@Override
			java.net.URI check(java.net.URI uri) {
				java.net.URI defaultPort = java.net.URI.create(uri.toString().replace(":" + uri.getPort(), ""));
				super.check(defaultPort);
				return uri;
			}
		};
		HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
		return new ModelAdDownloader(properties, guard, client);
	}

	@Test
	void downloadsAllowedPages() {
		assertThat(downloader(DataSize.ofKilobytes(1)).downloadAd(baseUrl + "/ok").text()).contains("MacBook Air M2");
	}

	@Test
	void rejectsPagesLargerThanTheLimit() {
		assertThatThrownBy(() -> downloader(DataSize.ofKilobytes(1)).downloadAd(baseUrl + "/big"))
			.isInstanceOf(DomainValidationException.class)
			.hasMessageContaining("larger than");
	}

	@Test
	void rejectsErrorResponses() {
		assertThatThrownBy(() -> downloader(DataSize.ofKilobytes(1)).downloadAd(baseUrl + "/error"))
			.isInstanceOf(DomainValidationException.class)
			.hasMessageContaining("HTTP 500");
	}

	@Test
	void validatesRedirectTargets() {
		assertThatThrownBy(() -> downloader(DataSize.ofKilobytes(1)).downloadAd(baseUrl + "/redirect-internal"))
			.isInstanceOf(DomainValidationException.class)
			.hasMessageContaining("can only be loaded from");
	}

	@Test
	void limitsTheNumberOfRedirects() {
		assertThatThrownBy(() -> downloader(DataSize.ofKilobytes(1)).downloadAd(baseUrl + "/redirect-loop"))
			.isInstanceOf(DomainValidationException.class)
			.hasMessageContaining("Too many redirects");
	}
}
