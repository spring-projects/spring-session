/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.jdbc;

import org.testcontainers.containers.Db2ContainerProvider;
import org.testcontainers.containers.JdbcDatabaseContainer;
import org.testcontainers.containers.MSSQLServerContainerProvider;
import org.testcontainers.containers.MariaDBContainerProvider;
import org.testcontainers.containers.MySQLContainerProvider;
import org.testcontainers.containers.PostgreSQLContainerProvider;
import org.testcontainers.oracle.OracleContainerProvider;

/**
 * Factories for various {@link JdbcDatabaseContainer}s.
 *
 * @author Vedran Pavic
 */
final class DatabaseContainers {

	private DatabaseContainers() {
	}

	static JdbcDatabaseContainer<?> db2() {
		return new Db2ContainerProvider().newInstance("11.5.7.0a");
	}

	static JdbcDatabaseContainer<?> mariaDb() {
		return new MariaDBContainerProvider().newInstance("10.8.3");
	}

	static JdbcDatabaseContainer<?> mySql() {
		return new MySQLContainerProvider().newInstance("8.0.30");
	}

	static JdbcDatabaseContainer<?> oracle() {
		return new OracleContainerProvider().newInstance("23.4-slim-faststart");
	}

	static JdbcDatabaseContainer<?> postgreSql() {
		return new PostgreSQLContainerProvider().newInstance("14.5-alpine");
	}

	static JdbcDatabaseContainer<?> sqlServer() {
		return new MSSQLServerContainerProvider().newInstance("2022-CU14-ubuntu-22.04");
	}

}
