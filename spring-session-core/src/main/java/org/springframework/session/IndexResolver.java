/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

import java.util.Map;

/**
 * Strategy interface for resolving the {@link Session}'s indexes.
 *
 * @param <S> the type of Session being handled
 * @author Rob Winch
 * @author Vedran Pavic
 * @since 2.2.0
 * @see FindByIndexNameSessionRepository
 */
public interface IndexResolver<S extends Session> {

	/**
	 * Resolve indexes for the session.
	 * @param session the session
	 * @return a map of resolved indexes, never {@code null}
	 */
	Map<String, String> resolveIndexesFor(S session);

}
