/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

import java.util.Collections;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import org.springframework.util.Assert;

/**
 * Base class for {@link IndexResolver}s that resolve a single index.
 *
 * @param <S> the type of Session being handled
 * @author Rob Winch
 * @author Vedran Pavic
 * @since 2.2.0
 */
public abstract class SingleIndexResolver<S extends Session> implements IndexResolver<S> {

	private final String indexName;

	protected SingleIndexResolver(String indexName) {
		Assert.notNull(indexName, "Index name must not be null");
		this.indexName = indexName;
	}

	protected String getIndexName() {
		return this.indexName;
	}

	public abstract @Nullable String resolveIndexValueFor(S session);

	public final Map<String, String> resolveIndexesFor(S session) {
		String indexValue = resolveIndexValueFor(session);
		return (indexValue != null) ? Collections.singletonMap(this.indexName, indexValue) : Collections.emptyMap();
	}

}
