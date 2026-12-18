/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package docs.http;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.test.context.ContextConfiguration;

/**
 * @author Rob Winch
 *
 */
@ContextConfiguration(classes = { HttpSessionListenerJavaConfigTests.MockConfig.class, RedisHttpSessionConfig.class })
class HttpSessionListenerJavaConfigTests extends AbstractHttpSessionListenerTests {

	@Configuration
	static class MockConfig {

		@Bean
		static RedisConnectionFactory redisConnectionFactory() {
			return AbstractHttpSessionListenerTests.createMockRedisConnection();
		}

		@Bean
		SecuritySessionDestroyedListener securitySessionDestroyedListener() {
			return new SecuritySessionDestroyedListener();
		}

	}

}
