/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.jdbc;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DatabasePopulator;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * Factories for various {@link DatabasePopulator}s.
 *
 * @author Vedran Pavic
 */
final class DatabasePopulators {

	private DatabasePopulators() {
	}

	static ResourceDatabasePopulator db2() {
		return new ResourceDatabasePopulator(new ClassPathResource("org/springframework/session/jdbc/schema-db2.sql"));
	}

	static ResourceDatabasePopulator mySql() {
		return new ResourceDatabasePopulator(
				new ClassPathResource("org/springframework/session/jdbc/schema-mysql.sql"));
	}

	static ResourceDatabasePopulator oracle() {
		return new ResourceDatabasePopulator(
				new ClassPathResource("org/springframework/session/jdbc/schema-oracle.sql"));
	}

	static ResourceDatabasePopulator postgreSql() {
		return new ResourceDatabasePopulator(
				new ClassPathResource("org/springframework/session/jdbc/schema-postgresql.sql"));
	}

	static ResourceDatabasePopulator sqlServer() {
		return new ResourceDatabasePopulator(
				new ClassPathResource("org/springframework/session/jdbc/schema-sqlserver.sql"));
	}

}
