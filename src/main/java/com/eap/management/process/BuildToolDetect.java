package com.eap.management.process;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import com.eap.management.config.BuildTool;

/** ディレクトリ内容からビルドツールを推定する（UI の初期選択用）。 */
public final class BuildToolDetect {
    private BuildToolDetect() {
    }

    public static Optional<BuildTool> detect(Path projectDir) {
        if (projectDir == null || !Files.isDirectory(projectDir)) {
            return Optional.empty();
        }
        if (Files.isRegularFile(projectDir.resolve("pom.xml"))) {
            return Optional.of(BuildTool.MAVEN);
        }
        if (Files.isRegularFile(projectDir.resolve("build.gradle"))
                || Files.isRegularFile(projectDir.resolve("build.gradle.kts"))
                || Files.isRegularFile(projectDir.resolve("settings.gradle"))
                || Files.isRegularFile(projectDir.resolve("settings.gradle.kts"))) {
            return Optional.of(BuildTool.GRADLE);
        }
        return Optional.empty();
    }
}
