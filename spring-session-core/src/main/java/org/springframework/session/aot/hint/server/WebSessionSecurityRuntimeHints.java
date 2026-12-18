/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.aot.hint.server;

import org.jspecify.annotations.Nullable;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.security.web.server.csrf.DefaultCsrfToken;
import org.springframework.util.ClassUtils;

/**
 * {@link RuntimeHintsRegistrar} for Reactive Session hints.
 *
 * @author Marcus Da Coregio
 */
class WebSessionSecurityRuntimeHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
		if (!ClassUtils.isPresent("org.springframework.web.server.WebSession", classLoader) || !ClassUtils
			.isPresent("org.springframework.security.web.server.csrf.DefaultCsrfToken", classLoader)) {
			return;
		}
		hints.reflection().registerType(DefaultCsrfToken.class);
	}

}
