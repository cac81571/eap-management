package com.eap.management.config;

import com.eap.management.process.Os;

public enum BuildTool {
    MAVEN,
    GRADLE;

    public String defaultBuildCommand() {
        return switch (this) {
            case MAVEN -> "mvn -DskipTests package";
            case GRADLE -> Os.isWindows() ? "gradlew.bat build -x test" : "./gradlew build -x test";
        };
    }

    public String defaultWarPath() {
        return switch (this) {
            case MAVEN -> "target/*.war";
            case GRADLE -> "build/libs/*.war";
        };
    }

    public String launchProjectNameHint() {
        return switch (this) {
            case MAVEN -> "空なら pom.xml の artifactId（なければディレクトリ名）";
            case GRADLE -> "空なら settings.gradle の rootProject.name（なければディレクトリ名）";
        };
    }

    public static BuildTool fromNullable(BuildTool value) {
        return value == null ? MAVEN : value;
    }
}
