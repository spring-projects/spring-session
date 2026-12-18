/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.jdbc;

import org.junit.jupiter.api.extension.ExtendWith;
import org.testcontainers.containers.JdbcDatabaseContainer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;

/**
 * Integration tests for {@link JdbcIndexedSessionRepository} using Microsoft SQL Server
 * 2017 database.
 *
 * @author Vedran Pavic
 */
@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration
class SqlServerJdbcIndexedSessionRepositoryITests extends AbstractContainerJdbcIndexedSessionRepositoryITests {

	@Configuration
	static class Config extends BaseContainerConfig {

		@Bean
		JdbcDatabaseContainer<?> databaseContainer() {
			JdbcDatabaseContainer<?> databaseContainer = DatabaseContainers.sqlServer();
			databaseContainer.start();
			return databaseContainer;
		}

		@Bean
		ResourceDatabasePopulator databasePopulator() {
			return DatabasePopulators.sqlServer();
		}

	}

}
