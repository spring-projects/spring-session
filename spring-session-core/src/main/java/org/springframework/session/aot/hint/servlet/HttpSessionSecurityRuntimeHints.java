/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.aot.hint.servlet;

import java.util.Arrays;
import java.util.Locale;
import java.util.TreeMap;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.security.web.savedrequest.DefaultSavedRequest;
import org.springframework.security.web.savedrequest.SavedCookie;
import org.springframework.util.ClassUtils;

/**
 * {@link RuntimeHintsRegistrar} for Servlet Session hints.
 *
 * @author Marcus Da Coregio
 */
class HttpSessionSecurityRuntimeHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
		if (!ClassUtils.isPresent("jakarta.servlet.http.HttpSession", classLoader)
				|| !ClassUtils.isPresent("org.springframework.security.web.csrf.DefaultCsrfToken", classLoader)) {
			return;
		}
		Arrays
			.asList(TypeReference.of(TreeMap.class), TypeReference.of(Locale.class),
					TypeReference.of(DefaultSavedRequest.class), TypeReference.of(DefaultCsrfToken.class),
					TypeReference.of(WebAuthenticationDetails.class), TypeReference.of(SavedCookie.class),
					TypeReference.of("java.lang.String$CaseInsensitiveComparator"))
			.forEach((type) -> hints.reflection().registerType(type, (hint) -> hint.withJavaSerialization(true)));
	}

}
