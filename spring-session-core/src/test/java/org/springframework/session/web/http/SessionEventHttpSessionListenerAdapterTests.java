/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.web.http;

import java.util.Arrays;
import java.util.Collections;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockServletContext;
import org.springframework.session.MapSession;
import org.springframework.session.Session;
import org.springframework.session.events.SessionCreatedEvent;
import org.springframework.session.events.SessionDestroyedEvent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests for {@link SessionEventHttpSessionListenerAdapter}.
 *
 * @author Rob Winch
 * @since 1.1
 */
@ExtendWith(MockitoExtension.class)
class SessionEventHttpSessionListenerAdapterTests {

	@Mock
	private HttpSessionListener listener1;

	@Mock
	private HttpSessionListener listener2;

	@Mock
	private ServletContext servletContext;

	@Captor
	private ArgumentCaptor<HttpSessionEvent> sessionEvent;

	private SessionDestroyedEvent destroyed;

	private SessionCreatedEvent created;

	private SessionEventHttpSessionListenerAdapter listener;

	@BeforeEach
	void setup() {
		this.listener = new SessionEventHttpSessionListenerAdapter(Arrays.asList(this.listener1, this.listener2));
		this.listener.setServletContext(new MockServletContext());

		Session session = new MapSession();
		this.destroyed = new SessionDestroyedEvent(this, session);
		this.created = new SessionCreatedEvent(this, session);
	}

	// We want relaxed constructor that will allow for an empty listeners to
	// make configuration easier (i.e. autowire all HttpSessionListeners and might get
	// none)
	@Test
	void constructorEmptyWorks() {
		new SessionEventHttpSessionListenerAdapter(Collections.emptyList());
	}

	/**
	 * Make sure that we short circuit onApplicationEvent as early as possible if no
	 * listeners
	 */
	@Test
	void onApplicationEventEmptyListenersDoesNotUseEvent() {
		this.listener = new SessionEventHttpSessionListenerAdapter(Collections.emptyList());
		this.destroyed = mock(SessionDestroyedEvent.class);

		this.listener.onApplicationEvent(this.destroyed);

		verifyNoMoreInteractions(this.destroyed, this.listener1, this.listener2);
	}

	@Test
	void onApplicationEventDestroyed() {
		this.listener.onApplicationEvent(this.destroyed);

		verify(this.listener1).sessionDestroyed(this.sessionEvent.capture());
		verify(this.listener2).sessionDestroyed(this.sessionEvent.capture());

		assertThat(this.sessionEvent.getValue().getSession().getId()).isEqualTo(this.destroyed.getSessionId());
	}

	@Test
	void onApplicationEventCreated() {
		this.listener.onApplicationEvent(this.created);

		verify(this.listener1).sessionCreated(this.sessionEvent.capture());
		verify(this.listener2).sessionCreated(this.sessionEvent.capture());

		assertThat(this.sessionEvent.getValue().getSession().getId()).isEqualTo(this.created.getSessionId());
	}

}
