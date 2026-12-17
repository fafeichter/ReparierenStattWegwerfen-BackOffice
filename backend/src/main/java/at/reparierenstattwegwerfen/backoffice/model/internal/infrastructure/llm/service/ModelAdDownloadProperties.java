package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.unit.DataSize;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
@ConfigurationProperties("backoffice.model.ad-download")
public record ModelAdDownloadProperties(
	@DefaultValue({"willhaben.at", "kleinanzeigen.de"}) List<String> allowedHosts,
	@DefaultValue("5s") Duration connectTimeout,
	@DefaultValue("15s") Duration readTimeout,
	@DefaultValue("5MB") DataSize maxBodySize,
	@DefaultValue("3") int maxRedirects) {

	public ModelAdDownloadProperties {
		allowedHosts = allowedHosts.stream().map(host -> host.trim().toLowerCase(Locale.ROOT)).toList();
	}
}
