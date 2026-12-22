/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link MapSessionRepository}.
 */
class MapSessionRepositoryTests {

	private MapSessionRepository repository;

	private MapSession session;

	@BeforeEach
	void setup() {
		this.repository = new MapSessionRepository(new ConcurrentHashMap<>());
		this.session = new MapSession();
	}

	@Test
	void getSessionExpired() {
		this.session.setMaxInactiveInterval(Duration.ofSeconds(1));
		this.session.setLastAccessedTime(Instant.now().minus(5, ChronoUnit.MINUTES));
		this.repository.save(this.session);

		assertThat(this.repository.findById(this.session.getId())).isNull();
	}

	@Test
	void createSessionDefaultExpiration() {
		Session session = this.repository.createSession();

		assertThat(session).isInstanceOf(MapSession.class);
		assertThat(session.getMaxInactiveInterval()).isEqualTo(new MapSession().getMaxInactiveInterval());
	}

	@Test
	void createSessionCustomDefaultExpiration() {
		Duration expectedMaxInterval = new MapSession().getMaxInactiveInterval().plusSeconds(10);
		this.repository.setDefaultMaxInactiveInterval(expectedMaxInterval);

		Session session = this.repository.createSession();

		assertThat(session.getMaxInactiveInterval()).isEqualTo(expectedMaxInterval);
	}

	@Test
	void changeSessionIdWhenNotYetSaved() {
		MapSession createSession = this.repository.createSession();

		String originalId = createSession.getId();
		createSession.changeSessionId();

		this.repository.save(createSession);

		assertThat(this.repository.findById(originalId)).isNull();
		assertThat(this.repository.findById(createSession.getId())).isNotNull();
	}

	@Test
	void changeSessionIdWhenSaved() {
		MapSession createSession = this.repository.createSession();

		this.repository.save(createSession);

		String originalId = createSession.getId();
		createSession.changeSessionId();

		this.repository.save(createSession);

		assertThat(this.repository.findById(originalId)).isNull();
		assertThat(this.repository.findById(createSession.getId())).isNotNull();
	}

	@Test // gh-1120
	void getAttributeNamesAndRemove() {
		MapSession session = this.repository.createSession();
		session.setAttribute("attribute1", "value1");
		session.setAttribute("attribute2", "value2");

		for (String attributeName : session.getAttributeNames()) {
			session.removeAttribute(attributeName);
		}

		assertThat(session.getAttributeNames()).isEmpty();
	}

}
