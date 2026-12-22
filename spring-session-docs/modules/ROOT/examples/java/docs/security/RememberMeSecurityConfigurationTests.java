/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package docs.security;

import java.time.Duration;
import java.util.Base64;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.session.web.http.SessionRepositoryFilter;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

/**
 * @author rwinch
 * @author Vedran Pavic
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = RememberMeSecurityConfiguration.class)
@WebAppConfiguration
@SuppressWarnings("rawtypes")
class RememberMeSecurityConfigurationTests<T extends Session> {

	@Autowired
	WebApplicationContext context;

	@Autowired
	SessionRepositoryFilter springSessionRepositoryFilter;

	@Autowired
	SessionRepository<T> sessions;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		// @formatter:off
		this.mockMvc = MockMvcBuilders
				.webAppContextSetup(this.context)
				.addFilters(this.springSessionRepositoryFilter)
				.apply(springSecurity())
				.build();
		// @formatter:on
	}

	@Test
	void authenticateWhenSpringSessionRememberMeEnabledThenCookieMaxAgeAndSessionExpirationSet() throws Exception {
		// @formatter:off
		MvcResult result = this.mockMvc
			.perform(formLogin())
			.andReturn();
		// @formatter:on

		Cookie cookie = result.getResponse().getCookie("SESSION");
		assertThat(cookie.getMaxAge()).isEqualTo(Integer.MAX_VALUE);
		T session = this.sessions.findById(new String(Base64.getDecoder().decode(cookie.getValue())));
		assertThat(session.getMaxInactiveInterval()).isEqualTo(Duration.ofDays(30));

	}

}
// end::class[]
