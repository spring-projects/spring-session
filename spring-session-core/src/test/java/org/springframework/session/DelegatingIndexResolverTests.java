/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link DelegatingIndexResolver}.
 *
 * @author Vedran Pavic
 */
class DelegatingIndexResolverTests {

	private DelegatingIndexResolver<MapSession> indexResolver;

	@BeforeEach
	void setUp() {
		this.indexResolver = new DelegatingIndexResolver<>(new TestIndexResolver("one"), new TestIndexResolver("two"));
	}

	@Test
	void resolve() {
		MapSession session = new MapSession();
		session.setAttribute("one", "first");
		session.setAttribute("two", "second");
		Map<String, String> indexes = this.indexResolver.resolveIndexesFor(session);
		assertThat(indexes).hasSize(2);
		assertThat(indexes.get("one")).isEqualTo("first");
		assertThat(indexes.get("two")).isEqualTo("second");
	}

	private static class TestIndexResolver implements IndexResolver<MapSession> {

		private final String supportedIndex;

		TestIndexResolver(String supportedIndex) {
			this.supportedIndex = supportedIndex;
		}

		@Override
		public Map<String, String> resolveIndexesFor(MapSession session) {
			return Collections.singletonMap(this.supportedIndex, session.getAttribute(this.supportedIndex));
		}

	}

}
