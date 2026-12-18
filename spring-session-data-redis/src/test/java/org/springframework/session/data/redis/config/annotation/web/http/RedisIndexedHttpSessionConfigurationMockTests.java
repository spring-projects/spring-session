/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.data.redis.config.annotation.web.http;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mock.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.RedisIndexedHttpSessionConfiguration.EnableRedisKeyspaceNotificationsInitializer;

import static org.assertj.core.api.Assertions.failBecauseExceptionWasNotThrown;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class RedisIndexedHttpSessionConfigurationMockTests {

	@Mock(strictness = Strictness.LENIENT)
	RedisConnectionFactory factory;

	@Mock
	RedisConnection connection;

	@BeforeEach
	void setup() {
		given(this.factory.getConnection()).willReturn(this.connection);
	}

	@Test
	void enableRedisKeyspaceNotificationsInitializerAfterPropertiesSetWhenNoOpThenNoInteractionWithConnectionFactory() {
		EnableRedisKeyspaceNotificationsInitializer init = new EnableRedisKeyspaceNotificationsInitializer(this.factory,
				ConfigureRedisAction.NO_OP);

		init.afterPropertiesSet();

		verifyNoMoreInteractions(this.factory);
	}

	@Test
	void enableRedisKeyspaceNotificationsInitializerAfterPropertiesSetWhenExceptionThenCloseConnection() {
		ConfigureRedisAction action = mock(ConfigureRedisAction.class);
		willThrow(new RuntimeException()).given(action).configure(this.connection);

		EnableRedisKeyspaceNotificationsInitializer init = new EnableRedisKeyspaceNotificationsInitializer(this.factory,
				action);

		try {
			init.afterPropertiesSet();
			failBecauseExceptionWasNotThrown(Throwable.class);
		}
		catch (Throwable success) {
		}

		verify(this.connection).close();
	}

	@Test
	void enableRedisKeyspaceNotificationsInitializerAfterPropertiesSetWhenNoExceptionThenCloseConnection() {
		ConfigureRedisAction action = mock(ConfigureRedisAction.class);

		EnableRedisKeyspaceNotificationsInitializer init = new EnableRedisKeyspaceNotificationsInitializer(this.factory,
				action);

		init.afterPropertiesSet();

		verify(this.connection).close();
	}

}
