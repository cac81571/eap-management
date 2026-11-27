package com.eap.management.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.eap.management.config.BuildTool;

class BuildToolDetectTest {
    @TempDir
    Path temp;

    @Test
    void detectsMavenFromPom() throws Exception {
        Files.writeString(temp.resolve("pom.xml"), "<project/>");
        assertEquals(BuildTool.MAVEN, BuildToolDetect.detect(temp).orElseThrow());
    }

    @Test
    void detectsGradleFromBuildFile() throws Exception {
        Files.writeString(temp.resolve("build.gradle"), "plugins {}");
        assertEquals(BuildTool.GRADLE, BuildToolDetect.detect(temp).orElseThrow());
    }

    @Test
    void prefersMavenWhenBothPresent() throws Exception {
        Files.writeString(temp.resolve("pom.xml"), "<project/>");
        Files.writeString(temp.resolve("build.gradle"), "plugins {}");
        assertEquals(BuildTool.MAVEN, BuildToolDetect.detect(temp).orElseThrow());
    }

    @Test
    void emptyWhenUnknown() {
        assertTrue(BuildToolDetect.detect(temp).isEmpty());
    }
}
