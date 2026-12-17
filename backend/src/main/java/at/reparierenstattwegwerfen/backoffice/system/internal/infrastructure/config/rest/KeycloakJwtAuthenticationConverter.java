package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.rest;

import org.jspecify.annotations.NonNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 17.09.2026
 */
@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

	private static final String REALM_ACCESS_CLAIM = "realm_access";
	private static final String ROLES_CLAIM = "roles";
	private static final String ROLE_PREFIX = "ROLE_";

	@Override
	public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
		// Extract Keycloak roles from 'realm_access.roles'
		List<? extends GrantedAuthority> authorities = extractRealmRoles(jwt);

		// Select the principal username
		String username = jwt.getClaimAsString(StandardClaimNames.PREFERRED_USERNAME);
		if (username == null) {
			username = jwt.getSubject();
		}
		if (username == null) {
			throw new IllegalArgumentException("Cannot resolve username: JWT missing both 'preferred_username' and 'sub' claims.");
		}

		// Build standard Spring Security UserDetails (empty string for unused password)
		UserDetails userDetails = User.builder()
			.username(username)
			.password("")
			.authorities(authorities)
			.build();

		// Return Authentication token with UserDetails as principal
		return new UsernamePasswordAuthenticationToken(userDetails, jwt, authorities);
	}

	@SuppressWarnings("unchecked")
	private List<? extends GrantedAuthority> extractRealmRoles(Jwt jwt) {
		Map<String, Object> realmAccess = jwt.getClaim(REALM_ACCESS_CLAIM);

		if (realmAccess == null || !realmAccess.containsKey(ROLES_CLAIM)) {
			return Collections.emptyList();
		}

		return ((List<String>) realmAccess.get(ROLES_CLAIM))
			.stream()
			.map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role))
			.toList();
	}
}