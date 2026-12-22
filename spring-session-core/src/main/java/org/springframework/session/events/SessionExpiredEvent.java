/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.events;

import org.springframework.session.Session;
import org.springframework.session.SessionRepository;

/**
 * For {@link SessionRepository} implementations that support it, this event is fired when
 * a {@link Session} is destroyed via expiration.
 *
 * @author Mark Anderson
 * @author Rob Winch
 * @since 1.1
 */
@SuppressWarnings("serial")
public class SessionExpiredEvent extends SessionDestroyedEvent {

	/**
	 * Create a new {@link SessionExpiredEvent}.
	 * @param source the source of the event
	 * @param session the session that was created
	 */
	public SessionExpiredEvent(Object source, Session session) {
		super(source, session);
	}

}
