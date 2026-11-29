package at.reparierenstattwegwerfen.backoffice.model.internal.domain.resolution;

import java.util.regex.Pattern;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
public record AdHtml(String webpageHtml) {

	// Pre-compile patterns for performance
	private static final Pattern CODE_BLOCKS = Pattern.compile("<(script|style|noscript|meta|link|iframe|header|footer|nav|aside|img)[^>]*?>[\\s\\S]*?</\\1>", Pattern.CASE_INSENSITIVE);
	private static final Pattern HTML_ENTITIES = Pattern.compile("&nbsp;|&amp;|&lt;|&gt;|&quot;|&#\\d+;");
	private static final Pattern WHITESPACE = Pattern.compile("\\s+");

	public AdHtml(String webpageHtml) {
		this.webpageHtml = stripHtmlTrash(webpageHtml);
	}

	private static String stripHtmlTrash(String html) {
		if (html == null || html.isBlank()) return "";

		// 1. Nukes scripts, styles, headers, footers, and nav bars entirely (including content inside them)
		String clean = CODE_BLOCKS.matcher(html).replaceAll(" ");
		// 3. Quick cleanup for common HTML entities
		clean = HTML_ENTITIES.matcher(clean).replaceAll(" ");

		// 3. Smashes all multi-spaces, tabs, and newlines into a single space
		return WHITESPACE.matcher(clean).replaceAll(" ").trim();
	}
}