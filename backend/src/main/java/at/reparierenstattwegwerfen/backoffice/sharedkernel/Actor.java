package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
@EqualsAndHashCode
public final class Actor {

	private static final String SYSTEM_USERNAME = "system";

	private final String username;
	private final boolean system;

	public Actor(String username, boolean system) {
		this.username = username;
		this.system = system;
	}

	public static Actor of(String username) {
		return new Actor(username, false);
	}

	public static Actor system() {
		return new Actor(SYSTEM_USERNAME, true);
	}
}