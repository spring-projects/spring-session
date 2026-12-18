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
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Tests for {@link HeaderHttpSessionIdResolver}.
 */
class HeaderHttpSessionIdResolverTests {

	private static final String HEADER_X_AUTH_TOKEN = "X-Auth-Token";

	private MockHttpServletRequest request;

	private MockHttpServletResponse response;

	private HeaderHttpSessionIdResolver resolver;

	@BeforeEach
	void setup() {
		this.request = new MockHttpServletRequest();
		this.response = new MockHttpServletResponse();
		this.resolver = HeaderHttpSessionIdResolver.xAuthToken();
	}

	@Test
	void createResolverWithXAuthTokenHeader() {
		HeaderHttpSessionIdResolver resolver = HeaderHttpSessionIdResolver.xAuthToken();
		assertThat(ReflectionTestUtils.getField(resolver, "headerName")).isEqualTo("X-Auth-Token");
	}

	@Test
	void createResolverWithAuthenticationInfoHeader() {
		HeaderHttpSessionIdResolver resolver = HeaderHttpSessionIdResolver.authenticationInfo();
		assertThat(ReflectionTestUtils.getField(resolver, "headerName")).isEqualTo("Authentication-Info");
	}

	@Test
	void createResolverWithCustomHeaderName() {
		HeaderHttpSessionIdResolver resolver = new HeaderHttpSessionIdResolver("Custom-Header");
		assertThat(ReflectionTestUtils.getField(resolver, "headerName")).isEqualTo("Custom-Header");
	}

	@Test
	void createResolverWithNullHeaderName() {
		assertThatIllegalArgumentException().isThrownBy(() -> new HeaderHttpSessionIdResolver(null))
			.withMessage("headerName cannot be null");
	}

	@Test
	void getRequestedSessionIdNull() {
		assertThat(this.resolver.resolveSessionIds(this.request)).isEmpty();
	}

	@Test
	void getRequestedSessionIdNotNull() {
		String sessionId = UUID.randomUUID().toString();
		setSessionId(sessionId);
		assertThat(this.resolver.resolveSessionIds(this.request)).isEqualTo(Collections.singletonList(sessionId));
	}

	@Test
	void onNewSession() {
		String sessionId = UUID.randomUUID().toString();
		this.resolver.setSessionId(this.request, this.response, sessionId);
		assertThat(getSessionId()).isEqualTo(sessionId);
	}

	@Test
	void onDeleteSession() {
		this.resolver.expireSession(this.request, this.response);
		assertThat(getSessionId()).isEmpty();
	}

	// the header is set as apposed to added
	@Test
	void onNewSessionMulti() {
		String sessionId = UUID.randomUUID().toString();
		this.resolver.setSessionId(this.request, this.response, sessionId);
		this.resolver.setSessionId(this.request, this.response, sessionId);
		assertThat(this.response.getHeaders(HEADER_X_AUTH_TOKEN).size()).isEqualTo(1);
		assertThat(this.response.getHeaders(HEADER_X_AUTH_TOKEN)).containsOnly(sessionId);
	}

	// the header is set as apposed to added
	@Test
	void onDeleteSessionMulti() {
		this.resolver.expireSession(this.request, this.response);
		this.resolver.expireSession(this.request, this.response);
		assertThat(this.response.getHeaders(HEADER_X_AUTH_TOKEN).size()).isEqualTo(1);
		assertThat(getSessionId()).isEmpty();
	}

	private void setSessionId(String sessionId) {
		this.request.addHeader(HEADER_X_AUTH_TOKEN, sessionId);
	}

	private String getSessionId() {
		return this.response.getHeader(HEADER_X_AUTH_TOKEN);
	}

}
