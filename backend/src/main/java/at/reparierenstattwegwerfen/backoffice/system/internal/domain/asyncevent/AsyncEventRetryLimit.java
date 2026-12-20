package at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AsyncEventRetryLimit {

	public static final int MAX_COMPLETION_ATTEMPTS = 3;

	public static boolean isReachedAfter(int completionAttempts) {
		return completionAttempts >= MAX_COMPLETION_ATTEMPTS;
	}
}