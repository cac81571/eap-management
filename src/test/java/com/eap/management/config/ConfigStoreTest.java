package com.eap.management.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigStoreTest {
    @TempDir
    Path temp;

    @Test
    void saveAndLoadRoundTrip() {
        Path file = temp.resolve("config.json");
        ConfigStore store = new ConfigStore(file);

        AppConfig config = new AppConfig();
        config.getEap().setHome("C:/eap");
        config.getEap().setHttpPort(8180);
        config.getEap().setDeployMode(DeployMode.CLI);
        config.getEap().setConsoleWindow(true);
        WarProject project = new WarProject();
        project.setName("shop");
        project.setProjectDir("C:/work/shop");
        project.setBuildTool(BuildTool.GRADLE);
        project.setBuildCommand("./gradlew build -x test");
        project.setWarPath("build/libs/*.war");
        project.setLaunchProjectName("shop-module");
        project.getEnv().add(new EnvVar("PROFILE", "dev"));
        config.getProjects().add(project);
        config.setSelectedProjectId(project.getId());
        config.getGlobalEnv().add(new EnvVar("JAVA_HOME", "C:/jdk"));

        store.save(config);
        AppConfig loaded = store.load();

        assertEquals("C:/eap", loaded.getEap().getHome());
        assertEquals(8180, loaded.getEap().getHttpPort());
        assertEquals(DeployMode.CLI, loaded.getEap().getDeployMode());
        assertTrue(loaded.getEap().isConsoleWindow());
        assertEquals(1, loaded.getProjects().size());
        assertEquals("shop", loaded.getProjects().getFirst().getName());
        assertEquals(BuildTool.GRADLE, loaded.getProjects().getFirst().getBuildTool());
        assertEquals("./gradlew build -x test", loaded.getProjects().getFirst().getBuildCommand());
        assertEquals("build/libs/*.war", loaded.getProjects().getFirst().getWarPath());
        assertEquals("shop-module", loaded.getProjects().getFirst().getLaunchProjectName());
        assertEquals("dev", loaded.getProjects().getFirst().getEnv().getFirst().getValue());
        assertEquals(project.getId(), loaded.getSelectedProjectId());
        assertTrue(loaded.isRemoveDeployedWars());
        assertTrue(file.toFile().exists());

        config.setRemoveDeployedWars(false);
        store.save(config);
        assertFalse(store.load().isRemoveDeployedWars());
    }

    @Test
    void ignoresUnknownPropertiesFromOtherBranches() throws Exception {
        Path file = temp.resolve("config.json");
        Files.writeString(file, """
                {
                  "eap": {
                    "home": "C:/eap",
                    "wildflyMavenPluginVersion": "6.2.0.Final"
                  }
                }
                """);
        assertEquals("C:/eap", new ConfigStore(file).load().getEap().getHome());
    }

    @Test
    void missingRemoveDeployedWarsDefaultsToTrue() throws Exception {
        Path file = temp.resolve("config.json");
        Files.writeString(file, "{\"eap\":{\"home\":\"C:/eap\"}}");
        assertTrue(new ConfigStore(file).load().isRemoveDeployedWars());
    }
}
