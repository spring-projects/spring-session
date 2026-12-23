/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.aot.hint.server;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.security.web.server.csrf.DefaultCsrfToken;
import org.springframework.util.ClassUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

/**
 * Tests for {@link WebSessionSecurityRuntimeHints}
 *
 * @author Marcus Da Coregio
 */
class WebSessionSecurityRuntimeHintsTests {

	private final RuntimeHints hints = new RuntimeHints();

	private final WebSessionSecurityRuntimeHints webSessionSecurityRuntimeHints = new WebSessionSecurityRuntimeHints();

	@Test
	void defaultCsrfTokenHasHints() {
		this.webSessionSecurityRuntimeHints.registerHints(this.hints, getClass().getClassLoader());
		assertThat(RuntimeHintsPredicates.reflection().onJavaSerialization(DefaultCsrfToken.class, true))
			.accepts(this.hints);
	}

	@Test
	void registerHintsWhenWebSessionMissingThenDoNotRegisterHints() {
		try (MockedStatic<ClassUtils> classUtilsMock = mockStatic(ClassUtils.class)) {
			classUtilsMock.when(() -> ClassUtils.isPresent(eq("org.springframework.web.server.WebSession"), any()))
				.thenReturn(false);
			this.webSessionSecurityRuntimeHints.registerHints(this.hints, getClass().getClassLoader());
			assertThat(this.hints.reflection().typeHints()).isEmpty();
		}
	}

	@Test
	void registerHintsWhenDefaultCsrfTokenMissingThenDoNotRegisterHints() {
		try (MockedStatic<ClassUtils> classUtilsMock = mockStatic(ClassUtils.class)) {
			classUtilsMock
				.when(() -> ClassUtils.isPresent(eq("org.springframework.security.web.server.csrf.DefaultCsrfToken"),
						any()))
				.thenReturn(false);
			this.webSessionSecurityRuntimeHints.registerHints(this.hints, getClass().getClassLoader());
			assertThat(this.hints.reflection().typeHints()).isEmpty();
		}
	}

	@Test
	void aotFactoriesContainsRegistrar() {
		boolean match = SpringFactoriesLoader.forResourceLocation("META-INF/spring/aot.factories")
			.load(RuntimeHintsRegistrar.class)
			.stream()
			.anyMatch((registrar) -> registrar instanceof WebSessionSecurityRuntimeHints);
		assertThat(match).isTrue();
	}

}
