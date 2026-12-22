/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link PrincipalNameIndexResolver}.
 *
 * @author Vedran Pavic
 */
class PrincipalNameIndexResolverTests {

	private static final String PRINCIPAL_NAME = "principalName";

	private static final String SPRING_SECURITY_CONTEXT = "SPRING_SECURITY_CONTEXT";

	private PrincipalNameIndexResolver<Session> indexResolver;

	@BeforeEach
	void setUp() {
		this.indexResolver = new PrincipalNameIndexResolver<>();
	}

	@Test
	void resolveFromPrincipalName() {
		MapSession session = new MapSession();
		session.setAttribute(FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME, PRINCIPAL_NAME);
		assertThat(this.indexResolver.resolveIndexValueFor(session)).isEqualTo(PRINCIPAL_NAME);
	}

	@Test
	void resolveFromSpringSecurityContext() {
		Authentication authentication = new UsernamePasswordAuthenticationToken(PRINCIPAL_NAME, "notused",
				AuthorityUtils.createAuthorityList("ROLE_USER"));
		SecurityContext context = new SecurityContextImpl();
		context.setAuthentication(authentication);
		MapSession session = new MapSession();
		session.setAttribute(SPRING_SECURITY_CONTEXT, context);
		assertThat(this.indexResolver.resolveIndexValueFor(session)).isEqualTo(PRINCIPAL_NAME);
	}

}
