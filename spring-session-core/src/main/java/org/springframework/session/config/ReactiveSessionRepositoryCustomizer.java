/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.config;

import org.springframework.session.ReactiveSessionRepository;

/**
 * Strategy that can be used to customize the {@link ReactiveSessionRepository} before it
 * is fully initialized, in particular to tune its configuration.
 *
 * @param <T> the {@link ReactiveSessionRepository} type
 * @author Vedran Pavic
 * @since 2.2.0
 */
@FunctionalInterface
public interface ReactiveSessionRepositoryCustomizer<T extends ReactiveSessionRepository> {

	/**
	 * Customize the {@link ReactiveSessionRepository}.
	 * @param sessionRepository the {@link ReactiveSessionRepository} to customize
	 */
	void customize(T sessionRepository);

}
