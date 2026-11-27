package com.eap.management.process;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** settings.gradle(.kts) から rootProject.name を読む。 */
public final class GradleProjectName {
    private static final Pattern ROOT_PROJECT_NAME = Pattern.compile(
            "rootProject\\s*\\.\\s*name\\s*=\\s*['\"]([^'\"]+)['\"]");

    private GradleProjectName() {
    }

    public static Optional<String> read(Path projectDir) {
        if (projectDir == null) {
            return Optional.empty();
        }
        Optional<String> fromKts = readFile(projectDir.resolve("settings.gradle.kts"));
        if (fromKts.isPresent()) {
            return fromKts;
        }
        return readFile(projectDir.resolve("settings.gradle"));
    }

    private static Optional<String> readFile(Path file) {
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            Matcher matcher = ROOT_PROJECT_NAME.matcher(text);
            if (matcher.find()) {
                String name = matcher.group(1).trim();
                return name.isEmpty() ? Optional.empty() : Optional.of(name);
            }
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
