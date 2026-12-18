/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

import java.util.Map;

import reactor.core.publisher.Mono;

/**
 * Allow finding sessions by the specified index name and index value.
 *
 * @param <S> the type of Session being managed by this
 * {@link ReactiveFindByIndexNameSessionRepository}
 * @author Marcus da Coregio
 * @since 3.3
 */
public interface ReactiveFindByIndexNameSessionRepository<S extends Session> {

	/**
	 * A session index that contains the current principal name (i.e. username).
	 * <p>
	 * It is the responsibility of the developer to ensure the index is populated since
	 * Spring Session is not aware of the authentication mechanism being used.
	 */
	String PRINCIPAL_NAME_INDEX_NAME = "PRINCIPAL_NAME_INDEX_NAME";

	/**
	 * Find a {@link Map} of the session id to the {@link Session} of all sessions that
	 * contain the specified index name index value.
	 * @param indexName the name of the index (i.e. {@link #PRINCIPAL_NAME_INDEX_NAME})
	 * @param indexValue the value of the index to search for.
	 * @return a {@code Map} (never {@code null}) of the session id to the {@code Session}
	 */
	Mono<Map<String, S>> findByIndexNameAndIndexValue(String indexName, String indexValue);

	/**
	 * A shortcut for {@link #findByIndexNameAndIndexValue(String, String)} that uses
	 * {@link #PRINCIPAL_NAME_INDEX_NAME} for the index name.
	 * @param principalName the principal name
	 * @return a {@code Map} (never {@code null}) of the session id to the {@code Session}
	 */
	default Mono<Map<String, S>> findByPrincipalName(String principalName) {
		return findByIndexNameAndIndexValue(PRINCIPAL_NAME_INDEX_NAME, principalName);
	}

}
