package com.eap.management.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GradleProjectNameTest {
    @TempDir
    Path temp;

    @Test
    void readsRootProjectNameFromSettingsGradle() throws Exception {
        Files.writeString(temp.resolve("settings.gradle"), """
                rootProject.name = 'shop-war'
                include 'app'
                """);
        assertEquals("shop-war", GradleProjectName.read(temp).orElseThrow());
    }

    @Test
    void prefersSettingsGradleKts() throws Exception {
        Files.writeString(temp.resolve("settings.gradle"), "rootProject.name = 'old'\n");
        Files.writeString(temp.resolve("settings.gradle.kts"), "rootProject.name = \"probe\"\n");
        assertEquals("probe", GradleProjectName.read(temp).orElseThrow());
    }

    @Test
    void emptyWhenMissing() {
        assertTrue(GradleProjectName.read(temp).isEmpty());
    }
}
