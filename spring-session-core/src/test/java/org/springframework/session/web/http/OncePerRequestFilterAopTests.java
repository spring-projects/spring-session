/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.web.http;

import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.session.SessionRepository;
import org.springframework.session.web.http.OncePerRequestFilterAopTests.Config;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThatCode;

@SpringJUnitConfig(classes = Config.class)
class OncePerRequestFilterAopTests {

	@Test
	void doFilterOnce(@Autowired final OncePerRequestFilter filter) {
		assertThatCode(() -> filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(),
				new MockFilterChain()))
			.as("`doFilter` does not throw NPE with the bean is being proxied by Spring AOP")
			.doesNotThrowAnyException();
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Configuration
	@EnableAspectJAutoProxy(proxyTargetClass = true)
	@Aspect
	public static class Config {

		@Bean
		public SessionRepository sessionRepository() {
			return Mockito.mock(SessionRepository.class);
		}

		@Bean
		public SessionRepositoryFilter filter() {
			return new SessionRepositoryFilter(sessionRepository());
		}

		@AfterReturning("execution(* SessionRepositoryFilter.doFilterInternal(..))")
		public void doInternalFilterPointcut() {
			// no op
		}

	}

}
