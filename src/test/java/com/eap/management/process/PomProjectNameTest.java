package com.eap.management.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PomProjectNameTest {
    @TempDir
    Path temp;

    @Test
    void readsArtifactIdEvenWhenNamePresent() throws Exception {
        Files.writeString(temp.resolve("pom.xml"), """
                <?xml version="1.0" encoding="UTF-8"?>
                <project>
                  <modelVersion>4.0.0</modelVersion>
                  <artifactId>shop-war</artifactId>
                  <name>shop</name>
                </project>
                """);
        assertEquals("shop-war", PomProjectName.read(temp).orElseThrow());
    }

    @Test
    void emptyWhenArtifactIdMissing() throws Exception {
        Files.writeString(temp.resolve("pom.xml"), """
                <?xml version="1.0" encoding="UTF-8"?>
                <project>
                  <modelVersion>4.0.0</modelVersion>
                  <name>shop</name>
                </project>
                """);
        assertTrue(PomProjectName.read(temp).isEmpty());
    }

    @Test
    void emptyWhenPomMissing() {
        assertTrue(PomProjectName.read(temp).isEmpty());
    }
}
