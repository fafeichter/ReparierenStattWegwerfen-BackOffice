package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.rest;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class JwtAuthenticationConfigTests {

	private static Jwt.Builder jwt() {
		return Jwt.withTokenValue("token")
			.header("alg", "none")
			.subject("1b3c5e7a-0000-0000-0000-000000000000")
			.claim("preferred_username", "fabian");
	}

	@Test
	void usesPreferredUsernameAsNameAndRealmRolesAsAuthorities() {
		Jwt token = jwt().claim("realm_access", Map.of("roles", List.of("backoffice-user", "offline_access"))).build();

		AbstractAuthenticationToken authentication = new JwtAuthenticationConfig().jwtAuthenticationConverter()
			.convert(token);

		assertThat(authentication).isInstanceOf(JwtAuthenticationToken.class);
		assertThat(authentication.getName()).isEqualTo("fabian");
		assertThat(authentication.getAuthorities()).extracting(GrantedAuthority::getAuthority)
			.filteredOn(authority -> authority.startsWith("ROLE_"))
			.containsExactlyInAnyOrder("ROLE_backoffice-user", "ROLE_offline_access");
	}

	@Test
	void tokensWithoutRealmRolesHaveNoAuthorities() {
		assertThat(new KeycloakRealmRolesConverter().convert(jwt().build())).isEmpty();
	}
}