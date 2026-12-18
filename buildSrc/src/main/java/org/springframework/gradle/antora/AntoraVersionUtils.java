/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.gradle.antora;

public class AntoraVersionUtils {

	public static String getDefaultAntoraVersion(String projectVersion) {
		int preReleaseIndex = getSnapshotIndex(projectVersion);
		return isSnapshot(projectVersion) ? projectVersion.substring(0, preReleaseIndex) : projectVersion;
	}

	public static String getDefaultAntoraPrerelease(String projectVersion) {
		if (isSnapshot(projectVersion)) {
			int preReleaseIndex = getSnapshotIndex(projectVersion);
			return projectVersion.substring(preReleaseIndex);
		}
		if (isPreRelease(projectVersion)) {
			return Boolean.TRUE.toString();
		}
		return null;
	}

	public static String getDefaultAntoraDisplayVersion(String projectVersion) {
		if (!isSnapshot(projectVersion) && isPreRelease(projectVersion)) {
			return getDefaultAntoraVersion(projectVersion);
		}
		return null;
	}

	private static boolean isSnapshot(String projectVersion) {
		return getSnapshotIndex(projectVersion) >= 0;
	}

	private static int getSnapshotIndex(String projectVersion) {
		return projectVersion.lastIndexOf("-SNAPSHOT");
	}

	private static boolean isPreRelease(String projectVersion) {
		return projectVersion.lastIndexOf("-") >= 0;
	}
}
