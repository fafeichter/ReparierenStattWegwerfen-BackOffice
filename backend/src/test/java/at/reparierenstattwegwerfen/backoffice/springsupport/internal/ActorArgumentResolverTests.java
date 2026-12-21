package at.reparierenstattwegwerfen.backoffice.springsupport.internal;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class ActorArgumentResolverTests {

	private final ActorArgumentResolver resolver = new ActorArgumentResolver();

	@AfterEach
	void clearContext() {
		SecurityContextHolder.clearContext();
	}

	private Object resolve() {
		return resolver.resolveArgument(mock(MethodParameter.class), null, null, null);
	}

	@Test
	void supportsActorParametersOnly() {
		MethodParameter actorParameter = mock(MethodParameter.class);
		doReturn(Actor.class).when(actorParameter).getParameterType();
		MethodParameter stringParameter = mock(MethodParameter.class);
		doReturn(String.class).when(stringParameter).getParameterType();

		assertThat(resolver.supportsParameter(actorParameter)).isTrue();
		assertThat(resolver.supportsParameter(stringParameter)).isFalse();
	}

	@Test
	void resolvesTheActorFromAJwtAuthentication() {
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").claim("sub", "jwt-user").build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

		assertThat(resolve()).isEqualTo(Actor.of("jwt-user"));
	}

	@Test
	void resolvesTheActorFromAnotherAuthenticatedUser() {
		SecurityContextHolder.getContext()
			.setAuthentication(UsernamePasswordAuthenticationToken.authenticated("basic-user", null, List.of()));

		assertThat(resolve()).isEqualTo(Actor.of("basic-user"));
	}

	@Test
	void failsWithoutAuthentication() {
		assertThatThrownBy(this::resolve)
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("No authenticated user available");
	}

	@Test
	void failsForAnUnauthenticatedUser() {
		SecurityContextHolder.getContext()
			.setAuthentication(UsernamePasswordAuthenticationToken.unauthenticated("basic-user", null));

		assertThatThrownBy(this::resolve).isInstanceOf(IllegalStateException.class);
	}
}