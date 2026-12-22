/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.data.redis;

import com.redis.testcontainers.RedisContainer;

import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

/**
 * Base class for Redis integration tests.
 *
 * @author Vedran Pavic
 */
public abstract class AbstractRedisITests {

	private static final String DOCKER_IMAGE = "redis:7.0.4-alpine";

	protected static class BaseConfig {

		@Bean
		public RedisContainer redisContainer() {
			RedisContainer redisContainer = new RedisContainer(
					RedisContainer.DEFAULT_IMAGE_NAME.withTag(RedisContainer.DEFAULT_TAG));
			redisContainer.start();
			return redisContainer;
		}

		@Bean
		public LettuceConnectionFactory redisConnectionFactory(RedisContainer redisContainer) {
			RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration(redisContainer.getHost(),
					redisContainer.getFirstMappedPort());
			return new LettuceConnectionFactory(configuration);
		}

	}

}
