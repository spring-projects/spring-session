/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.data.redis;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import org.springframework.session.MapSession;
import org.springframework.session.Session;
import org.springframework.util.Assert;

/**
 * A {@link Function} that converts a {@link Map} representing Redis hash to a
 * {@link MapSession}.
 * <p>
 * This implementation never returns {@code null}; custom mappers used via
 * {@code setRedisSessionMapper} may return {@code null} to signal an unloadable session.
 *
 * @author Vedran Pavic
 * @author Marcus da Coregio
 * @since 2.2.0
 */
public final class RedisSessionMapper implements BiFunction<String, Map<String, Object>, @Nullable MapSession> {

	/**
	 * The key in the hash representing {@link Session#getCreationTime()}.
	 */
	static final String CREATION_TIME_KEY = "creationTime";

	/**
	 * The key in the hash representing {@link Session#getLastAccessedTime()}.
	 */
	static final String LAST_ACCESSED_TIME_KEY = "lastAccessedTime";

	/**
	 * The key in the hash representing {@link Session#getMaxInactiveInterval()}.
	 */
	static final String MAX_INACTIVE_INTERVAL_KEY = "maxInactiveInterval";

	/**
	 * The prefix of the key in the hash used for session attributes. For example, if the
	 * session contained an attribute named {@code attributeName}, then there would be an
	 * entry in the hash named {@code sessionAttr:attributeName} that mapped to its value.
	 */
	static final String ATTRIBUTE_PREFIX = "sessionAttr:";

	private static <T> T getRequired(Map<String, Object> map, String key) {
		T value = (T) map.get(key);
		if (value == null) {
			throw new IllegalStateException(key + " key must not be null");
		}
		return value;
	}

	@Override
	public MapSession apply(String sessionId, Map<String, Object> map) {
		Assert.hasText(sessionId, "sessionId must not be empty");
		Assert.notEmpty(map, "map must not be empty");
		MapSession session = new MapSession(sessionId);
		Long creationTime = getRequired(map, CREATION_TIME_KEY);
		session.setCreationTime(Instant.ofEpochMilli(creationTime));
		Long lastAccessedTime = getRequired(map, LAST_ACCESSED_TIME_KEY);
		session.setLastAccessedTime(Instant.ofEpochMilli(lastAccessedTime));
		Integer maxInactiveInterval = getRequired(map, MAX_INACTIVE_INTERVAL_KEY);
		session.setMaxInactiveInterval(Duration.ofSeconds(maxInactiveInterval));
		map.forEach((name, value) -> {
			if (name.startsWith(ATTRIBUTE_PREFIX)) {
				session.setAttribute(name.substring(ATTRIBUTE_PREFIX.length()), value);
			}
		});
		return session;
	}

}
