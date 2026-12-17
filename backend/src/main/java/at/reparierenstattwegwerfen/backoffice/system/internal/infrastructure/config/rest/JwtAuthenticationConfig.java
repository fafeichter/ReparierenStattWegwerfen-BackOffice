package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
@Configuration
public class JwtAuthenticationConfig {

	@Bean
	JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setPrincipalClaimName(StandardClaimNames.PREFERRED_USERNAME);
		converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRolesConverter());
		return converter;
	}
}
