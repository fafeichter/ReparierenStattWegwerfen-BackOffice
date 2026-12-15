package at.reparierenstattwegwerfen.backoffice.springsupport;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public final class Actors {

	private Actors() {
	}

	public static Actor from(UserDetails user) {
		return Actor.of(user.getUsername());
	}
}