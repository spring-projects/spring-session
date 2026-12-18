/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample;

import org.springframework.session.web.context.AbstractHttpSessionApplicationInitializer;

// @formatter:off
// tag::class[]
public class Initializer extends AbstractHttpSessionApplicationInitializer { // <1>

	public Initializer() {
		super(Config.class); // <2>
	}

}
// end::class[]
// @formatter:on
