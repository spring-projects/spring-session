/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.data.redis.config;

import reactor.core.publisher.Mono;

import org.springframework.data.redis.connection.ReactiveRedisConnection;

/**
 * Allows specifying a strategy for configuring and validating Redis using a Reactive
 * connection.
 *
 * @author Marcus da Coregio
 * @since 3.3
 */
public interface ConfigureReactiveRedisAction {

	Mono<Void> configure(ReactiveRedisConnection connection);

	/**
	 * An implementation of {@link ConfigureReactiveRedisAction} that does nothing.
	 */
	ConfigureReactiveRedisAction NO_OP = (connection) -> Mono.empty();

}
