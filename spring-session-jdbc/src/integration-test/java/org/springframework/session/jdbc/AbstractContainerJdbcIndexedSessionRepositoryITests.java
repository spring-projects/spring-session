/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.jdbc;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import org.testcontainers.containers.JdbcDatabaseContainer;

import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.DatabasePopulator;

/**
 * Base class for Testcontainers based {@link JdbcIndexedSessionRepository} integration
 * tests.
 *
 * @author Vedran Pavic
 */
abstract class AbstractContainerJdbcIndexedSessionRepositoryITests extends AbstractJdbcIndexedSessionRepositoryITests {

	static class BaseContainerConfig extends BaseConfig {

		@Bean
		HikariDataSource dataSource(JdbcDatabaseContainer databaseContainer) {
			HikariDataSource dataSource = new HikariDataSource();
			dataSource.setJdbcUrl(databaseContainer.getJdbcUrl());
			dataSource.setUsername(databaseContainer.getUsername());
			dataSource.setPassword(databaseContainer.getPassword());
			dataSource.setDriverClassName(databaseContainer.getDriverClassName());
			return dataSource;
		}

		@Bean
		DataSourceInitializer dataSourceInitializer(DataSource dataSource, DatabasePopulator databasePopulator) {
			DataSourceInitializer initializer = new DataSourceInitializer();
			initializer.setDataSource(dataSource);
			initializer.setDatabasePopulator(databasePopulator);
			return initializer;
		}

	}

}
