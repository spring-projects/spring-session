/*
 * Copyright 2014-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.session.data.redis;

import java.lang.reflect.Constructor;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;

import org.springframework.data.redis.connection.ReactiveSubscription;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.session.MapSession;
import org.springframework.session.data.redis.ReactiveRedisIndexedSessionRepository.RedisSession;
import org.springframework.session.events.SessionCreatedEvent;
import org.springframework.session.events.SessionExpiredEvent;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link ReactiveRedisIndexedSessionRepository}.
 *
 * @author Burak Kalaycı
 * @author Kalent Chia
 */
@SuppressWarnings("unchecked")
class ReactiveRedisIndexedSessionRepositoryTests {

	private static final String SESSION_KEY_PREFIX = "spring:session:sessions:";

	private final ReactiveRedisOperations<String, Object> sessionRedisOperations = mock(Answers.RETURNS_DEEP_STUBS);

	private final ReactiveRedisTemplate<String, String> keyEventsOperations = mock(Answers.RETURNS_DEEP_STUBS);

	private final SortedSetReactiveRedisSessionExpirationStore expirationStore = mock(
			SortedSetReactiveRedisSessionExpirationStore.class);

	private final ReactiveRedisSessionIndexer indexer = mock(ReactiveRedisSessionIndexer.class);

	private ReactiveRedisIndexedSessionRepository repository;

	private Sinks.Many<ReactiveSubscription.Message<String, String>> destroyedMessages;

	private Sinks.Many<ReactiveSubscription.Message<String, Object>> createdMessages;

	@BeforeEach
	void setUp() {
		given(this.sessionRedisOperations.rename(anyString(), anyString())).willReturn(Mono.empty());
		given(this.sessionRedisOperations.delete(anyString())).willReturn(Mono.just(1L));
		given(this.sessionRedisOperations.hasKey(anyString())).willReturn(Mono.just(true));
		given(this.sessionRedisOperations.opsForHash().putAll(anyString(), any(Map.class))).willReturn(Mono.just(true));
		given(this.sessionRedisOperations.opsForHash().entries(anyString())).willReturn(Flux.empty());
		given(this.sessionRedisOperations.convertAndSend(anyString(), any())).willReturn(Mono.just(1L));
		given(this.sessionRedisOperations.opsForValue().append(anyString(), anyString())).willReturn(Mono.just(1L));
		given(this.sessionRedisOperations.expire(anyString(), any(Duration.class))).willReturn(Mono.just(true));
		given(this.sessionRedisOperations.opsForSet().add(anyString(), any())).willReturn(Mono.just(1L));
		given(this.sessionRedisOperations.opsForSet().remove(anyString(), any())).willReturn(Mono.just(1L));
		given(this.sessionRedisOperations.opsForSet().members(anyString())).willReturn(Flux.empty());
		given(this.expirationStore.add(anyString(), any())).willReturn(Mono.empty());
		given(this.expirationStore.remove(anyString())).willReturn(Mono.empty());
		given(this.indexer.update(any())).willReturn(Mono.empty());
		given(this.indexer.delete(anyString())).willReturn(Mono.empty());

		this.repository = new ReactiveRedisIndexedSessionRepository(this.sessionRedisOperations,
				this.keyEventsOperations);
		ReflectionTestUtils.setField(this.repository, "expirationStore", this.expirationStore);
		ReflectionTestUtils.setField(this.repository, "indexer", this.indexer);
		this.repository.setSessionIdGenerator(() -> "new-session-id");
	}

	@AfterEach
	void tearDown() {
		if (this.repository != null) {
			this.repository.destroy();
		}
	}

	@Test
	void saveWhenSessionIdChangedThenRemovesOriginalIdFromExpirationStore() throws Exception {
		MapSession cached = completeSession("original-session-id");
		RedisSession session = newRedisSession(cached, false);
		String originalId = session.getId();
		String changedId = session.changeSessionId();

		assertThat(originalId).isEqualTo("original-session-id");
		assertThat(changedId).isEqualTo("new-session-id");

		StepVerifier.create(this.repository.save(session)).expectComplete().verify(Duration.ofSeconds(2));

		verify(this.sessionRedisOperations).hasKey(SESSION_KEY_PREFIX + "original-session-id");
		verify(this.expirationStore).remove(eq(originalId));
		verify(this.expirationStore).add(eq(changedId), any());
		verify(this.expirationStore, never()).remove(eq(changedId));
	}

	@Test
	void deleteByIdWhenSessionHashAlreadyGoneThenRemovesIndexesAndExpiration() {
		StepVerifier.create(this.repository.deleteById("gone-session-id"))
			.expectComplete()
			.verify(Duration.ofSeconds(2));

		verify(this.indexer).delete("gone-session-id");
		verify(this.expirationStore).remove("gone-session-id");
	}

	@Test
	void saveWhenSessionInvalidatedThenDoesNotWriteDelta() throws Exception {
		given(this.sessionRedisOperations.hasKey(anyString())).willReturn(Mono.just(false));

		RedisSession session = newRedisSession(completeSession("deleted-session-id"), false);
		session.setLastAccessedTime(Instant.ofEpochMilli(1_700_000_000_100L));

		StepVerifier.create(this.repository.save(session))
			.expectErrorSatisfies((ex) -> assertThat(ex).isInstanceOf(IllegalStateException.class)
				.hasMessage("Session was invalidated"))
			.verify(Duration.ofSeconds(2));

		verify(this.sessionRedisOperations).hasKey(SESSION_KEY_PREFIX + "deleted-session-id");
		verify(this.sessionRedisOperations.opsForHash(), never()).putAll(anyString(), any());
		verify(this.indexer, never()).update(any());
		verify(this.expirationStore, never()).add(anyString(), any());
	}

	@Test
	void saveWhenSessionIdChangedAndOriginalMissingThenDoesNotWrite() throws Exception {
		given(this.sessionRedisOperations.hasKey(anyString())).willReturn(Mono.just(false));

		RedisSession session = newRedisSession(completeSession("original-session-id"), false);
		assertThat(session.changeSessionId()).isEqualTo("new-session-id");

		StepVerifier.create(this.repository.save(session))
			.expectErrorSatisfies((ex) -> assertThat(ex).isInstanceOf(IllegalStateException.class)
				.hasMessage("Session was invalidated"))
			.verify(Duration.ofSeconds(2));

		verify(this.sessionRedisOperations).hasKey(SESSION_KEY_PREFIX + "original-session-id");
		verify(this.sessionRedisOperations, never()).rename(anyString(), anyString());
		verify(this.sessionRedisOperations.opsForHash(), never()).putAll(anyString(), any());
		verify(this.expirationStore, never()).add(anyString(), any());
	}

	@Test
	void saveWhenNewSessionThenDoesNotCheckHasKey() throws Exception {
		RedisSession session = newRedisSession(completeSession("new-session-id"), true);

		StepVerifier.create(this.repository.save(session)).expectComplete().verify(Duration.ofSeconds(2));

		verify(this.sessionRedisOperations, never()).hasKey(anyString());
		verify(this.indexer).update(session);
		verify(this.expirationStore).add(eq("new-session-id"), any());
	}

	@Test
	void onKeyDestroyedWhenHashUnreadableThenListenerKeepsHandlingLaterEvents() throws Exception {
		given(this.sessionRedisOperations.opsForHash().entries(anyString())).willAnswer((invocation) -> {
			String key = invocation.getArgument(0);
			if (key.endsWith(":broken")) {
				return incompleteSessionEntries();
			}
			if (key.endsWith(":before") || key.endsWith(":after")) {
				return completeSessionEntries();
			}
			return Flux.empty();
		});

		Set<String> expired = ConcurrentHashMap.newKeySet();
		this.repository.setEventPublisher((event) -> {
			if (event instanceof SessionExpiredEvent expiredEvent) {
				expired.add(expiredEvent.getSessionId());
			}
		});
		subscribeToEvents();

		emitExpired("before");
		emitExpired("broken");
		emitExpired("after");

		await().atMost(Duration.ofSeconds(2)).untilAsserted(() -> {
			assertThat(expired).contains("before", "after");
			assertThat(expired).doesNotContain("broken");
		});
	}

	@Test
	void onKeyDestroyedWhenHashUnreadableThenCleansIndexAndExpiration() throws Exception {
		given(this.sessionRedisOperations.opsForHash().entries(SESSION_KEY_PREFIX + "broken"))
			.willReturn(incompleteSessionEntries());

		Set<String> expired = ConcurrentHashMap.newKeySet();
		this.repository.setEventPublisher((event) -> {
			if (event instanceof SessionExpiredEvent expiredEvent) {
				expired.add(expiredEvent.getSessionId());
			}
		});
		subscribeToEvents();

		emitExpired("broken");

		await().atMost(Duration.ofSeconds(2)).untilAsserted(() -> {
			verify(this.indexer).delete("broken");
			verify(this.expirationStore).remove("broken");
			verify(this.sessionRedisOperations).delete(SESSION_KEY_PREFIX + "broken");
			assertThat(expired).doesNotContain("broken");
		});
	}

	@Test
	void onSessionCreatedWhenMappingFailsThenListenerKeepsHandlingLaterEvents() throws Exception {
		Set<String> created = ConcurrentHashMap.newKeySet();
		this.repository.setEventPublisher((event) -> {
			if (event instanceof SessionCreatedEvent createdEvent) {
				created.add(createdEvent.getSessionId());
			}
		});
		subscribeToEvents();

		emitCreated("broken", incompleteSessionMap());
		emitCreated("after", completeSessionMap());

		await().atMost(Duration.ofSeconds(2)).untilAsserted(() -> {
			assertThat(created).contains("after");
			assertThat(created).doesNotContain("broken");
		});
	}

	private void subscribeToEvents() throws Exception {
		this.destroyedMessages = Sinks.many().unicast().onBackpressureBuffer();
		this.createdMessages = Sinks.many().unicast().onBackpressureBuffer();
		given(this.sessionRedisOperations.listenToPattern(anyString()))
			.willReturn((Flux) this.createdMessages.asFlux());
		given(this.keyEventsOperations.listenToChannel(any(), any()))
			.willReturn((Flux) this.destroyedMessages.asFlux());
		this.repository.disableCleanupTask();
		this.repository.afterPropertiesSet();
	}

	private void emitExpired(String sessionId) {
		ReactiveSubscription.Message<String, String> message = mock(ReactiveSubscription.Message.class);
		given(message.getChannel()).willReturn(this.repository.getSessionExpiredChannel());
		given(message.getMessage()).willReturn(SESSION_KEY_PREFIX + "expires:" + sessionId);
		assertThat(this.destroyedMessages.tryEmitNext(message).isSuccess()).isTrue();
	}

	private void emitCreated(String sessionId, Map<String, Object> entries) {
		ReactiveSubscription.Message<String, Object> message = mock(ReactiveSubscription.Message.class);
		given(message.getChannel()).willReturn(this.repository.getSessionCreatedChannel(sessionId));
		given(message.getMessage()).willReturn(entries);
		assertThat(this.createdMessages.tryEmitNext(message).isSuccess()).isTrue();
	}

	private static MapSession completeSession(String sessionId) {
		MapSession cached = new MapSession(sessionId);
		cached.setCreationTime(Instant.ofEpochMilli(1_700_000_000_000L));
		cached.setLastAccessedTime(Instant.ofEpochMilli(1_700_000_000_000L));
		cached.setMaxInactiveInterval(Duration.ofMinutes(30));
		return cached;
	}

	private static Map<String, Object> completeSessionMap() {
		Map<String, Object> map = new HashMap<>();
		map.put(RedisSessionMapper.CREATION_TIME_KEY, 1_700_000_000_000L);
		map.put(RedisSessionMapper.LAST_ACCESSED_TIME_KEY, 1_700_000_000_000L);
		map.put(RedisSessionMapper.MAX_INACTIVE_INTERVAL_KEY, 1800);
		return map;
	}

	private static Map<String, Object> incompleteSessionMap() {
		Map<String, Object> map = new HashMap<>();
		map.put(RedisSessionMapper.LAST_ACCESSED_TIME_KEY, 1L);
		return map;
	}

	private static Flux<Map.Entry<Object, Object>> completeSessionEntries() {
		return entries(completeSessionMap());
	}

	private static Flux<Map.Entry<Object, Object>> incompleteSessionEntries() {
		return entries(incompleteSessionMap());
	}

	private static Flux<Map.Entry<Object, Object>> entries(Map<String, Object> map) {
		return Flux.fromIterable(map.entrySet()).map((entry) -> Map.entry(entry.getKey(), entry.getValue()));
	}

	private RedisSession newRedisSession(MapSession cached, boolean isNew) throws Exception {
		Class<?> redisSessionClass = null;
		for (Class<?> nested : ReactiveRedisIndexedSessionRepository.class.getDeclaredClasses()) {
			if (nested.getSimpleName().equals("RedisSession")) {
				redisSessionClass = nested;
				break;
			}
		}
		assertThat(redisSessionClass).isNotNull();
		Constructor<?> constructor = redisSessionClass
			.getDeclaredConstructor(ReactiveRedisIndexedSessionRepository.class, MapSession.class, boolean.class);
		constructor.setAccessible(true);
		return (RedisSession) constructor.newInstance(this.repository, cached, isNew);
	}

}
