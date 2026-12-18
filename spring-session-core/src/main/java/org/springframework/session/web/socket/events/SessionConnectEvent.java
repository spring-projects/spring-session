/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.web.socket.events;

import org.springframework.context.ApplicationEvent;
import org.springframework.session.web.socket.handler.WebSocketConnectHandlerDecoratorFactory;
import org.springframework.session.web.socket.handler.WebSocketRegistryListener;
import org.springframework.web.socket.WebSocketSession;

/**
 * Similar to Spring {@link org.springframework.web.socket.messaging.SessionConnectEvent}
 * except that it provides access to the {@link WebSocketSession} to allow mapping the
 * Spring Session to the {@link WebSocketSession}.
 *
 * @author Rob Winch
 * @since 1.0
 * @see WebSocketRegistryListener
 * @see WebSocketConnectHandlerDecoratorFactory
 */
@SuppressWarnings("serial")
public class SessionConnectEvent extends ApplicationEvent {

	private final WebSocketSession webSocketSession;

	public SessionConnectEvent(Object source, WebSocketSession webSocketSession) {
		super(source);
		this.webSocketSession = webSocketSession;
	}

	public WebSocketSession getWebSocketSession() {
		return this.webSocketSession;
	}

}
