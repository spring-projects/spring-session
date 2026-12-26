/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.jdbc;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.session.FlushMode;
import org.springframework.session.events.AbstractSessionEvent;
import org.springframework.session.events.SessionCreatedEvent;
import org.springframework.session.events.SessionDeletedEvent;
import org.springframework.session.events.SessionExpiredEvent;
import org.springframework.session.jdbc.JdbcIndexedSessionRepository.JdbcSession;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for JDBC session events.
 */
class JdbcSessionEventsITests {

	private final List<AbstractSessionEvent> events = new ArrayList<>();

	private EmbeddedDatabase database;

	private TransactionTemplate transactions;

	private JdbcIndexedSessionRepository repository;

	@BeforeEach
	void setUp() {
		this.database = new EmbeddedDatabaseBuilder().generateUniqueName(true)
			.setType(EmbeddedDatabaseType.H2)
			.addScript("org/springframework/session/jdbc/schema-h2.sql")
			.build();
		this.transactions = new TransactionTemplate(new DataSourceTransactionManager(this.database));
		this.repository = new JdbcIndexedSessionRepository(new JdbcTemplate(this.database), this.transactions);
		this.repository.setApplicationEventPublisher((event) -> this.events.add((AbstractSessionEvent) event));
	}

	@AfterEach
	void tearDown() {
		this.database.shutdown();
	}

	@Test
	void publishesCreatedAndDeletedOnceWithAttributes() {
		JdbcSession session = this.repository.createSession();
		session.setAttribute("first", "one");
		session.setAttribute("second", "two");
		assertThat(this.events).isEmpty();

		this.repository.save(session);
		this.repository.save(session);
		assertThat(this.events).hasSize(1);
		assertThat(this.events.get(0)).isInstanceOf(SessionCreatedEvent.class);
		assertThat(this.events.get(0).getSessionId()).isEqualTo(session.getId());
		assertThat(this.events.get(0).getSession().getAttributeNames()).containsExactlyInAnyOrder("first", "second");

		this.repository.deleteById(session.getId());
		this.repository.deleteById(session.getId());
		assertThat(this.events).hasSize(2);
		assertThat(this.events.get(1)).isInstanceOf(SessionDeletedEvent.class);
		assertThat(this.events.get(1).getSessionId()).isEqualTo(session.getId());
		assertThat((String) this.events.get(1).getSession().getAttribute("second")).isEqualTo("two");
	}

	@Test
	void publishesExpirationOnLookupAndCleanup() {
		JdbcSession onLookup = expiredSession();
		JdbcSession onCleanup = expiredSession();
		JdbcSession active = this.repository.createSession();
		this.repository.save(active);
		JdbcSession unlimited = this.repository.createSession();
		unlimited.setMaxInactiveInterval(Duration.ofSeconds(-1));
		unlimited.setLastAccessedTime(Instant.now().minusSeconds(5000));
		this.repository.save(unlimited);
		this.events.clear();

		assertThat(this.repository.findById(onLookup.getId())).isNull();
		this.repository.cleanUpExpiredSessions();
		this.repository.cleanUpExpiredSessions();

		assertThat(this.events).hasSize(2).allMatch((event) -> event instanceof SessionExpiredEvent);
		assertThat(this.events).extracting(AbstractSessionEvent::getSessionId)
			.containsExactlyInAnyOrder(onLookup.getId(), onCleanup.getId());
		assertThat(this.repository.findById(active.getId())).isNotNull();
		assertThat(this.repository.findById(unlimited.getId())).isNotNull();
	}

	@Test
	void doesNotDeleteRenewedSessionFromStaleCleanupSelection() {
		JdbcSession session = this.repository.createSession();
		this.repository.save(session);
		this.events.clear();
		this.repository.setGetExpiredSessionsQuery(
				"""
						SELECT S.PRIMARY_ID, S.SESSION_ID, S.CREATION_TIME, S.LAST_ACCESS_TIME, S.MAX_INACTIVE_INTERVAL, SA.ATTRIBUTE_NAME, SA.ATTRIBUTE_BYTES
						FROM %TABLE_NAME% S
						LEFT JOIN %TABLE_NAME%_ATTRIBUTES SA ON S.PRIMARY_ID = SA.SESSION_PRIMARY_ID
						WHERE S.EXPIRY_TIME > ?
						ORDER BY S.PRIMARY_ID
						""");

		this.repository.cleanUpExpiredSessions();

		assertThat(this.events).isEmpty();
		assertThat(this.repository.findById(session.getId())).isNotNull();
	}

	@Test
	void cleanupKeepsAttributesLazyAndEventChangesDoNotFlush() {
		JdbcSession session = expiredSession();
		new JdbcTemplate(this.database).update(
				"UPDATE SPRING_SESSION_ATTRIBUTES SET ATTRIBUTE_BYTES = ? WHERE ATTRIBUTE_NAME = ?",
				new byte[] { 1, 2, 3 }, "first");
		this.repository.setFlushMode(FlushMode.IMMEDIATE);
		this.events.clear();

		this.repository.cleanUpExpiredSessions();

		assertThat(this.events).hasSize(1);
		assertThat(this.events.get(0).getSessionId()).isEqualTo(session.getId());
		this.events.get(0).getSession().setAttribute("extra", "value");
		assertThat(this.repository.findById(session.getId())).isNull();
	}

	@Test
	void publishesOnlyAfterCommitAndSuppressesRolledBackEvents() {
		JdbcSession session = this.repository.createSession();
		this.transactions.executeWithoutResult((status) -> {
			this.repository.save(session);
			assertThat(this.events).isEmpty();
			status.setRollbackOnly();
		});
		assertThat(this.events).isEmpty();
		assertThat(this.repository.findById(session.getId())).isNull();

		JdbcSession committed = this.repository.createSession();
		this.transactions.executeWithoutResult((status) -> {
			this.repository.save(committed);
			assertThat(this.events).isEmpty();
		});
		assertThat(this.events).hasSize(1);
		assertThat(this.events.get(0)).isInstanceOf(SessionCreatedEvent.class);
		this.events.clear();

		this.transactions.executeWithoutResult((status) -> {
			this.repository.deleteById(committed.getId());
			assertThat(this.events).isEmpty();
			status.setRollbackOnly();
		});
		assertThat(this.events).isEmpty();
		assertThat(this.repository.findById(committed.getId())).isNotNull();
	}

	@Test
	void publishesForRequiresNewTransactionWhenOuterTransactionRollsBack() {
		TransactionTemplate requiresNew = new TransactionTemplate(this.transactions.getTransactionManager());
		requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		JdbcIndexedSessionRepository isolated = new JdbcIndexedSessionRepository(new JdbcTemplate(this.database),
				requiresNew);
		isolated.setApplicationEventPublisher((event) -> this.events.add((AbstractSessionEvent) event));
		JdbcSession session = isolated.createSession();

		this.transactions.executeWithoutResult((status) -> {
			isolated.save(session);
			assertThat(this.events).hasSize(1);
			status.setRollbackOnly();
		});

		assertThat(this.events).hasSize(1);
		assertThat(this.events.get(0)).isInstanceOf(SessionCreatedEvent.class);
		assertThat(isolated.findById(session.getId())).isNotNull();
	}

	private JdbcSession expiredSession() {
		JdbcSession session = this.repository.createSession();
		session.setAttribute("first", "one");
		session.setAttribute("second", "two");
		session.setLastAccessedTime(Instant.now().minusSeconds(5000));
		this.repository.save(session);
		return session;
	}

}
