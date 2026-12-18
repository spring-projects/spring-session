/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.events;

import org.springframework.session.Session;

/**
 * Base class for events fired when a {@link Session} is destroyed explicitly.
 *
 * @author Rob Winch
 * @since 1.0
 */
@SuppressWarnings("serial")
public class SessionDestroyedEvent extends AbstractSessionEvent {

	/**
	 * Create a new {@link SessionDestroyedEvent}.
	 * @param source the source of the event
	 * @param session the session that was created
	 */
	public SessionDestroyedEvent(Object source, Session session) {
		super(source, session);
	}

}
