/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample;

import org.springframework.boot.SpringApplication;

public class JdbcJsonAttributeTestApplication {

	public static void main(String[] args) {
		SpringApplication.from(JdbcJsonAttributeApplication::main).with(TestContainersConfig.class).run(args);
	}

}
