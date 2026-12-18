/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.jdbc;

import org.springframework.session.SessionIdGenerator;

public class FixedSessionIdGenerator implements SessionIdGenerator {

	private final String id;

	public FixedSessionIdGenerator(String id) {
		this.id = id;
	}

	@Override
	public String generate() {
		return this.id;
	}

}
