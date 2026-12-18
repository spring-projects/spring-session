/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.web.http;

import java.util.Collections;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link CompositeHttpSessionIdResolver}.
 *
 * @author Yanming Zhou
 */
class CompositeHttpSessionIdResolverTests {

	private static final String HEADER_X_AUTH_TOKEN = "X-Auth-Token";

	private static final String HEADER_AUTHENTICATION_INFO = "Authentication-Info";

	private MockHttpServletRequest request;

	private MockHttpServletResponse response;

	private CompositeHttpSessionIdResolver resolver;

	@BeforeEach
	void setup() {
		this.request = new MockHttpServletRequest();
		this.response = new MockHttpServletResponse();
		this.resolver = new CompositeHttpSessionIdResolver(HeaderHttpSessionIdResolver.xAuthToken(),
				HeaderHttpSessionIdResolver.authenticationInfo());
	}

	@Test
	void getRequestedSessionIdNull() {
		assertThat(this.resolver.resolveSessionIds(this.request)).isEmpty();
	}

	@Test
	void resolveSessionIdsByXAuthToken() {
		String sessionId = UUID.randomUUID().toString();
		this.request.addHeader(HEADER_X_AUTH_TOKEN, sessionId);
		assertThat(this.resolver.resolveSessionIds(this.request)).isEqualTo(Collections.singletonList(sessionId));
	}

	@Test
	void resolveSessionIdsByAuthenticationInfo() {
		String sessionId = UUID.randomUUID().toString();
		this.request.addHeader(HEADER_AUTHENTICATION_INFO, sessionId);
		assertThat(this.resolver.resolveSessionIds(this.request)).isEqualTo(Collections.singletonList(sessionId));
	}

	@Test
	void onNewSession() {
		String sessionId = UUID.randomUUID().toString();
		this.resolver.setSessionId(this.request, this.response, sessionId);
		assertThat(this.response.getHeader(HEADER_X_AUTH_TOKEN)).isEqualTo(sessionId);
		assertThat(this.response.getHeader(HEADER_AUTHENTICATION_INFO)).isEqualTo(sessionId);
	}

	@Test
	void onDeleteSession() {
		this.resolver.expireSession(this.request, this.response);
		assertThat(this.response.getHeader(HEADER_X_AUTH_TOKEN)).isEmpty();
		assertThat(this.response.getHeader(HEADER_AUTHENTICATION_INFO)).isEmpty();
	}

}
