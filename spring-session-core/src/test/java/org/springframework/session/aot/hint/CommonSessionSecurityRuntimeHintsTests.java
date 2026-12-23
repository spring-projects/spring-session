/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.aot.hint;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeHint;
import org.springframework.aot.hint.TypeReference;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.core.io.support.SpringFactoriesLoader;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link CommonSessionSecurityRuntimeHints}
 *
 * @author Marcus Da Coregio
 */
class CommonSessionSecurityRuntimeHintsTests {

	private final RuntimeHints hints = new RuntimeHints();

	private final CommonSessionSecurityRuntimeHints commonSessionSecurityRuntimeHints = new CommonSessionSecurityRuntimeHints();

	@ParameterizedTest
	@MethodSource("getSerializationHintTypes")
	void commonSecurityTypesHasHints(TypeReference typeReference) {
		this.commonSessionSecurityRuntimeHints.registerHints(this.hints, getClass().getClassLoader());
		assertThat(RuntimeHintsPredicates.reflection().onJavaSerialization(typeReference, true)).accepts(this.hints);
	}

	@Test
	void oauth2AuthenticationExceptionHasOAuth2ClientCondition() {
		this.commonSessionSecurityRuntimeHints.registerHints(this.hints, getClass().getClassLoader());
		TypeHint typeHint = this.hints.reflection()
			.getTypeHint(TypeReference.of("org.springframework.security.oauth2.core.OAuth2AuthenticationException"));
		assertThat(typeHint.getReachableType()).isEqualTo(TypeReference
			.of("org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken"));
	}

	@Test
	void aotFactoriesContainsRegistrar() {
		boolean match = SpringFactoriesLoader.forResourceLocation("META-INF/spring/aot.factories")
			.load(RuntimeHintsRegistrar.class)
			.stream()
			.anyMatch((registrar) -> registrar instanceof CommonSessionSecurityRuntimeHints);
		assertThat(match).isTrue();
	}

	private static Stream<TypeReference> getSerializationHintTypes() {
		return Stream.of(TypeReference.of("org.springframework.security.core.context.SecurityContextImpl"),
				TypeReference.of("org.springframework.security.core.authority.SimpleGrantedAuthority"),
				TypeReference.of("org.springframework.security.core.userdetails.User"),
				TypeReference.of("org.springframework.security.authentication.AbstractAuthenticationToken"),
				TypeReference.of("org.springframework.security.authentication.UsernamePasswordAuthenticationToken"),
				TypeReference.of("org.springframework.security.core.AuthenticationException"),
				TypeReference.of("org.springframework.security.authentication.BadCredentialsException"),
				TypeReference.of("org.springframework.security.core.userdetails.UsernameNotFoundException"),
				TypeReference.of("org.springframework.security.authentication.AccountExpiredException"),
				TypeReference.of("org.springframework.security.authentication.ProviderNotFoundException"),
				TypeReference.of("org.springframework.security.authentication.DisabledException"),
				TypeReference.of("org.springframework.security.authentication.LockedException"),
				TypeReference.of("org.springframework.security.authentication.AuthenticationServiceException"),
				TypeReference.of("org.springframework.security.authentication.CredentialsExpiredException"),
				TypeReference.of("org.springframework.security.authentication.InsufficientAuthenticationException"),
				TypeReference
					.of("org.springframework.security.web.authentication.session.SessionAuthenticationException"),
				TypeReference
					.of("org.springframework.security.web.authentication.rememberme.RememberMeAuthenticationException"),
				TypeReference.of("org.springframework.security.core.userdetails.User$AuthorityComparator"),
				TypeReference.of("org.springframework.security.oauth2.server.resource.BearerTokenAuthenticationToken"),
				TypeReference
					.of("org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken"),
				TypeReference.of("org.springframework.security.oauth2.core.OAuth2AuthenticationException"),
				TypeReference.of("org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken"),
				TypeReference
					.of("org.springframework.security.oauth2.client.authentication.OAuth2LoginAuthenticationToken"),
				TypeReference
					.of("org.springframework.security.oauth2.client.authentication.OAuth2AuthorizationCodeAuthenticationToken"),
				TypeReference.of("org.springframework.security.oauth2.core.OAuth2AuthenticationException"));
	}

}
