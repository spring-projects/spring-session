/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.config;

import org.springframework.session.SessionRepository;

/**
 * Strategy that can be used to customize the {@link SessionRepository} before it is fully
 * initialized, in particular to tune its configuration.
 *
 * @param <T> the {@link SessionRepository} type
 * @author Vedran Pavic
 * @since 2.2.0
 */
@FunctionalInterface
public interface SessionRepositoryCustomizer<T extends SessionRepository> {

	/**
	 * Customize the {@link SessionRepository}.
	 * @param sessionRepository the {@link SessionRepository} to customize
	 */
	void customize(T sessionRepository);

}
