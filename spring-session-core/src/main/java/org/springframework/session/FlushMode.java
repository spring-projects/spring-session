/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

/**
 * Supported modes of writing the session to session store.
 *
 * @author Rob Winch
 * @author Vedran Pavic
 * @since 2.2.0
 */
public enum FlushMode {

	/**
	 * Only writes to session store when {@link SessionRepository#save(Session)} is
	 * invoked. In a web environment this is typically done as soon as the HTTP response
	 * is committed.
	 */
	ON_SAVE,

	/**
	 * Writes to session store as soon as possible. For example
	 * {@link SessionRepository#createSession()} will write the session to session store.
	 * Another example is that setting an attribute using
	 * {@link Session#setAttribute(String, Object)} will also write to session store
	 * immediately.
	 */
	IMMEDIATE

}
