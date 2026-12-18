/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.session.CookieWebSessionIdResolver;
import org.springframework.web.server.session.WebSessionIdResolver;

/**
 * @author Eleftheria Stein
 */
@Configuration
public class CookieConfig {

	// tag::webflux-cookie-serializer[]
	@Bean
	public WebSessionIdResolver webSessionIdResolver() {
		CookieWebSessionIdResolver resolver = new CookieWebSessionIdResolver();
		resolver.setCookieName("JSESSIONID"); // <1>
		resolver.addCookieInitializer((builder) -> builder.path("/")); // <2>
		resolver.addCookieInitializer((builder) -> builder.sameSite("Strict")); // <3>
		return resolver;
	}
	// end::webflux-cookie-serializer[]

}
