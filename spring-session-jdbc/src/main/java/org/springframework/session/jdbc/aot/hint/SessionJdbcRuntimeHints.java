/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.session.jdbc.aot.hint;

import org.jspecify.annotations.Nullable;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;

/**
 * A {@link RuntimeHintsRegistrar} for JDBC Session hints.
 *
 * @author Marcus Da Coregio
 */
class SessionJdbcRuntimeHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
		hints.reflection()
			.registerType(TypeReference.of("javax.sql.DataSource"),
					(hint) -> hint.withMembers(MemberCategory.INVOKE_DECLARED_METHODS));
		hints.resources()
			.registerPattern("org/springframework/session/jdbc/schema-db2.sql")
			.registerPattern("org/springframework/session/jdbc/schema-derby.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-db2.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-derby.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-h2.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-hsqldb.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-mysql.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-oracle.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-postgresql.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-sqlite.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-sqlserver.sql")
			.registerPattern("org/springframework/session/jdbc/schema-drop-sybase.sql")
			.registerPattern("org/springframework/session/jdbc/schema-h2.sql")
			.registerPattern("org/springframework/session/jdbc/schema-hsqldb.sql")
			.registerPattern("org/springframework/session/jdbc/schema-mysql.sql")
			.registerPattern("org/springframework/session/jdbc/schema-oracle.sql")
			.registerPattern("org/springframework/session/jdbc/schema-postgresql.sql")
			.registerPattern("org/springframework/session/jdbc/schema-sqlite.sql")
			.registerPattern("org/springframework/session/jdbc/schema-sqlserver.sql")
			.registerPattern("org/springframework/session/jdbc/schema-sybase.sql");
	}

}
