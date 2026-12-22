/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.convention;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.spring.gradle.conventions.settings.SpringConventionsExtension;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.gradle.maven.SpringMavenPlugin;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies only the wiring {@link SpringMavenPlugin} adds. What the applied release-tools
 * plugins do (POM generation, license checks, signing, deployment) is tested in release-tools.
 */
public class SpringMavenPluginTest {

	@TempDir
	private Path projectDir;

	@Test
	public void applyWhenJavaPluginThenPublishPluginsAppliedAndJarsRegistered() {
		Project project = project();
		project.getPlugins().apply("java");
		project.getPlugins().apply(SpringMavenPlugin.class);

		assertThat(project.getPlugins().hasPlugin("maven-publish")).isTrue();
		assertThat(project.getTasks().findByName("javadocJar")).isNotNull();
		assertThat(project.getTasks().findByName("sourcesJar")).isNotNull();
	}

	@Test
	public void applyWhenJavaPluginAppliedLaterThenJarsRegistered() {
		Project project = project();
		project.getPlugins().apply(SpringMavenPlugin.class);
		project.getPlugins().apply("java");

		assertThat(project.getTasks().findByName("javadocJar")).isNotNull();
		assertThat(project.getTasks().findByName("sourcesJar")).isNotNull();
	}

	@Test
	public void applyWhenNoJavaPluginThenJarsNotRegistered() {
		Project project = project();
		project.getPlugins().apply(SpringMavenPlugin.class);

		assertThat(project.getPlugins().hasPlugin("maven-publish")).isTrue();
		assertThat(project.getTasks().findByName("javadocJar")).isNull();
	}

	/**
	 * Registers the {@code spring} extension that {@code io.spring.conventions.settings}
	 * adds to every project in a real build, and the root {@code LICENSE} that it reads.
	 */
	private Project project() {
		try {
			Files.writeString(this.projectDir.resolve("LICENSE"), "Apache License\nVersion 2.0\n");
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
		Project project = ProjectBuilder.builder().withProjectDir(this.projectDir.toFile()).build();
		SpringConventionsExtension spring = project.getObjects()
			.newInstance(SpringConventionsExtension.class, project.provider(project::getProjectDir),
					project.getObjects());
		spring.getProjectIdentifier().set("spring-session");
		project.getExtensions().add(SpringConventionsExtension.class, "spring", spring);
		return project;
	}

}
