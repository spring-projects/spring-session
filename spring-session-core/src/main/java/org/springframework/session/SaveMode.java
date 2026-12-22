/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

/**
 * Supported modes of tracking and saving session changes to session store.
 *
 * @author Rob Winch
 * @author Vedran Pavic
 * @since 2.2.0
 */
public enum SaveMode {

	/**
	 * Save only changes made to session, for instance using
	 * {@link Session#setAttribute(String, Object)}. In highly concurrent environments,
	 * this mode minimizes the risk of attributes being overwritten during processing of
	 * parallel requests.
	 */
	ON_SET_ATTRIBUTE,

	/**
	 * Same as {@link #ON_SET_ATTRIBUTE} with addition of saving attributes that have been
	 * read using {@link Session#getAttribute(String)}.
	 */
	ON_GET_ATTRIBUTE,

	/**
	 * Always save all session attributes, regardless of the interaction with the session.
	 * In highly concurrent environments, this mode increases the risk of attributes being
	 * overwritten during processing of parallel requests.
	 */
	ALWAYS

}
