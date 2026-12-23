/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.aot.hint;

import java.util.Arrays;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;

/**
 * A {@link RuntimeHintsRegistrar} for common session security hints.
 *
 * @author Marcus Da Coregio
 */
class CommonSessionSecurityRuntimeHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
		registerSecurityHintsIfNeeded(hints);
		registerOAuth2ResourceServerHintsIfNeeded(hints);
		// Must be last: the resource server hints also register
		// OAuth2AuthenticationException, and only the last condition is kept
		registerOAuth2ClientHintsIfNeeded(hints);
	}

	private void registerSecurityHintsIfNeeded(RuntimeHints hints) {
		Arrays.asList(TypeReference.of("org.springframework.security.core.context.SecurityContextImpl"),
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
				TypeReference.of("org.springframework.security.core.userdetails.User$AuthorityComparator"))
			.forEach((type) -> hints.reflection()
				.registerType(type, (hint) -> hint.withJavaSerialization(true)
					.onReachableType(
							TypeReference.of("org.springframework.security.core.context.SecurityContextImpl"))));
	}

	private void registerOAuth2ResourceServerHintsIfNeeded(RuntimeHints hints) {
		Arrays.asList(
				TypeReference.of("org.springframework.security.oauth2.server.resource.BearerTokenAuthenticationToken"),
				TypeReference
					.of("org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken"),
				TypeReference.of("org.springframework.security.oauth2.core.OAuth2AuthenticationException"))
			.forEach((type) -> hints.reflection()
				.registerType(type, (hint) -> hint.withJavaSerialization(true)
					.onReachableType(TypeReference
						.of("org.springframework.security.oauth2.server.resource.BearerTokenAuthenticationToken"))));
	}

	private void registerOAuth2ClientHintsIfNeeded(RuntimeHints hints) {
		Arrays.asList(TypeReference.of("org.springframework.security.oauth2.core.AbstractOAuth2Token"),
				TypeReference.of("org.springframework.security.oauth2.core.OAuth2AccessToken"),
				TypeReference.of("org.springframework.security.oauth2.core.OAuth2AccessToken$TokenType"),
				TypeReference.of("org.springframework.security.oauth2.core.AuthenticationMethod"),
				TypeReference.of("org.springframework.security.oauth2.core.ClientAuthenticationMethod"),
				TypeReference.of("org.springframework.security.oauth2.core.AuthorizationGrantType"),
				TypeReference.of("org.springframework.security.oauth2.core.OAuth2RefreshToken"),
				TypeReference.of("org.springframework.security.oauth2.core.OAuth2AuthenticationException"),
				TypeReference.of("org.springframework.security.oauth2.core.user.OAuth2UserAuthority"),
				TypeReference.of("org.springframework.security.oauth2.core.user.DefaultOAuth2User"),
				TypeReference.of("org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority"),
				TypeReference.of("org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser"),
				TypeReference.of("org.springframework.security.oauth2.core.oidc.OidcIdToken"),
				TypeReference.of("org.springframework.security.oauth2.core.oidc.OidcUserInfo"),
				TypeReference.of("org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest"),
				TypeReference.of("org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationResponseType"),
				TypeReference.of("org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken"),
				TypeReference.of("org.springframework.security.oauth2.client.OAuth2AuthorizedClient"),
				TypeReference
					.of("org.springframework.security.oauth2.client.authentication.OAuth2LoginAuthenticationToken"),
				TypeReference
					.of("org.springframework.security.oauth2.client.authentication.OAuth2AuthorizationCodeAuthenticationToken"),
				TypeReference.of("org.springframework.security.oauth2.client.registration.ClientRegistration"),
				TypeReference
					.of("org.springframework.security.oauth2.client.registration.ClientRegistration$ProviderDetails"),
				TypeReference
					.of("org.springframework.security.oauth2.client.registration.ClientRegistration$ProviderDetails$UserInfoEndpoint"),
				TypeReference.of("net.minidev.json.JSONObject"),
				TypeReference.of("com.nimbusds.oauth2.sdk.util.OrderedJSONObject"))
			.forEach((type) -> hints.reflection()
				.registerType(type, (hint) -> hint.withJavaSerialization(true)
					.onReachableType(TypeReference
						.of("org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken"))));
	}

}
