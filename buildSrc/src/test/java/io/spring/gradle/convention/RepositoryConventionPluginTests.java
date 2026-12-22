/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.convention;

import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;

import org.springframework.gradle.repository.SpringRepositoryPlugin;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests that the {@code io.spring.convention.repository} plugin ID applies
 * {@link SpringRepositoryPlugin}. The repositories themselves are tested in
 * spring-security-release-tools.
 */
public class RepositoryConventionPluginTests {

	@Test
	public void applyByIdThenAppliesSpringRepositoryPlugin() {
		Project project = ProjectBuilder.builder().build();
		project.getPluginManager().apply("io.spring.convention.repository");

		assertThat(project.getPlugins().hasPlugin(SpringRepositoryPlugin.class)).isTrue();
	}

}
