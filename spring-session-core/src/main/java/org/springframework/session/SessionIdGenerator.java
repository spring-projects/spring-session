/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

import org.springframework.lang.NonNull;

/**
 * An interface for specifying a strategy for generating session identifiers.
 *
 * @author Marcus da Coregio
 * @since 3.2
 */
public interface SessionIdGenerator {

	@NonNull
	String generate();

}
