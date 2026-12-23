/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.support.GenericConversionService;
import org.springframework.core.serializer.Deserializer;
import org.springframework.core.serializer.Serializer;
import org.springframework.core.serializer.support.DeserializingConverter;
import org.springframework.core.serializer.support.SerializingConverter;
import org.springframework.security.jackson.SecurityJacksonModules;
import org.springframework.session.config.SessionRepositoryCustomizer;
import org.springframework.session.jdbc.JdbcIndexedSessionRepository;

@Configuration(proxyBeanMethods = false)
public class SessionConfig implements BeanClassLoaderAware {

	private static final String CREATE_SESSION_ATTRIBUTE_QUERY = """
			INSERT INTO %TABLE_NAME%_ATTRIBUTES (SESSION_PRIMARY_ID, ATTRIBUTE_NAME, ATTRIBUTE_BYTES)
			VALUES (?, ?, convert_from(?, 'UTF8')::jsonb)
			ON CONFLICT (SESSION_PRIMARY_ID, ATTRIBUTE_NAME)
			DO UPDATE SET ATTRIBUTE_BYTES = EXCLUDED.ATTRIBUTE_BYTES
			""";

	private static final String UPDATE_SESSION_ATTRIBUTE_QUERY = """
			UPDATE %TABLE_NAME%_ATTRIBUTES
			SET ATTRIBUTE_BYTES = convert_from(?, 'UTF8')::jsonb
			WHERE SESSION_PRIMARY_ID = ?
			AND ATTRIBUTE_NAME = ?
			""";

	private ClassLoader classLoader;

	@Bean
	SessionRepositoryCustomizer<JdbcIndexedSessionRepository> customizer() {
		return (sessionRepository) -> {
			sessionRepository.setCreateSessionAttributeQuery(CREATE_SESSION_ATTRIBUTE_QUERY);
			sessionRepository.setUpdateSessionAttributeQuery(UPDATE_SESSION_ATTRIBUTE_QUERY);
		};
	}

	@Bean("springSessionConversionService")
	public GenericConversionService springSessionConversionService() {
		JsonMapper mapper = JsonMapper.builder()
			.addModules(SecurityJacksonModules.getModules(this.classLoader))
			.build();
		GenericConversionService converter = new GenericConversionService();
		converter.addConverter(Object.class, byte[].class, new SerializingConverter(new JsonSerializer(mapper)));
		converter.addConverter(byte[].class, Object.class, new DeserializingConverter(new JsonDeserializer(mapper)));
		return converter;
	}

	@Override
	public void setBeanClassLoader(ClassLoader classLoader) {
		this.classLoader = classLoader;
	}

	static class JsonSerializer implements Serializer<Object> {

		private final ObjectMapper objectMapper;

		JsonSerializer(ObjectMapper objectMapper) {
			this.objectMapper = objectMapper;
		}

		@Override
		public void serialize(Object object, OutputStream outputStream) throws IOException {
			this.objectMapper.writeValue(outputStream, object);
		}

	}

	static class JsonDeserializer implements Deserializer<Object> {

		private final ObjectMapper objectMapper;

		JsonDeserializer(ObjectMapper objectMapper) {
			this.objectMapper = objectMapper;
		}

		@Override
		public Object deserialize(InputStream inputStream) throws IOException {
			return this.objectMapper.readValue(inputStream, Object.class);
		}

	}

}
