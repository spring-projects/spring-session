/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.web.http;

import java.util.List;
import java.util.stream.Stream;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Composite {@link HttpSessionIdResolver} implementation that iterates over a given
 * collection of delegate {@link HttpSessionIdResolver} instances.
 *
 * @author Yanming Zhou
 */
public class CompositeHttpSessionIdResolver implements HttpSessionIdResolver {

	private final HttpSessionIdResolver[] resolvers;

	public CompositeHttpSessionIdResolver(HttpSessionIdResolver... resolvers) {
		this.resolvers = resolvers;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<String> resolveSessionIds(HttpServletRequest request) {
		return Stream.of(this.resolvers)
			.flatMap((resolver) -> resolver.resolveSessionIds(request).stream())
			.distinct()
			.toList();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
		for (HttpSessionIdResolver resolver : this.resolvers) {
			resolver.setSessionId(request, response, sessionId);
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void expireSession(HttpServletRequest request, HttpServletResponse response) {
		for (HttpSessionIdResolver resolver : this.resolvers) {
			resolver.expireSession(request, response);
		}
	}

}
