package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public final class Actor {

	private static final String SYSTEM_USERNAME = "system";

	String username;
	boolean system;

	public static Actor of(String username) {
		return new Actor(username, false);
	}

	public static Actor system() {
		return new Actor(SYSTEM_USERNAME, true);
	}
}