package com.eap.management.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import com.eap.management.config.BuildTool;
import com.eap.management.config.WarProject;
import com.eap.management.process.BuildToolDetect;
import com.eap.management.process.GradleProjectName;
import com.eap.management.process.PomProjectName;

public class ProjectEditDialog extends JDialog {
    private final JTextField name = new JTextField();
    private final JTextField projectDir = new JTextField();
    private final JRadioButton mavenTool = new JRadioButton("Maven");
    private final JRadioButton gradleTool = new JRadioButton("Gradle");
    private final JTextField buildCommand = new JTextField();
    private final JTextField warPath = new JTextField();
    private final JTextField deployName = new JTextField();
    private final JTextField launchProjectName = new JTextField();
    private final JTextField yamlConfig = new JTextField();
    private final JTextField appUrl = new JTextField();
    private BuildTool currentTool;
    private boolean accepted;

    public ProjectEditDialog(JFrame owner, WarProject project) {
        super(owner, project.getName().isBlank() ? "プロジェクト追加" : "プロジェクト編集", true);
        setLayout(new BorderLayout(8, 8));

        currentTool = project.getBuildTool();
        name.setText(project.getName());
        projectDir.setText(project.getProjectDir());
        mavenTool.setSelected(currentTool == BuildTool.MAVEN);
        gradleTool.setSelected(currentTool == BuildTool.GRADLE);
        ButtonGroup toolGroup = new ButtonGroup();
        toolGroup.add(mavenTool);
        toolGroup.add(gradleTool);
        buildCommand.setText(project.getBuildCommand());
        warPath.setText(project.getWarPath());
        deployName.setText(project.getDeployName());
        deployName.putClientProperty("JTextField.placeholderText", "空ならビルドした WAR のファイル名そのまま");
        launchProjectName.setText(project.getLaunchProjectName());
        yamlConfig.setText(project.getYamlConfig());
        yamlConfig.putClientProperty("JTextField.placeholderText",
                "空なら未使用（例: custom.yaml）。カンマ区切り可");
        appUrl.setText(project.getAppUrl());
        appUrl.putClientProperty("JTextField.placeholderText", "/app または http://localhost:8080/app");
        refreshLaunchPlaceholder();

        mavenTool.addActionListener(e -> onBuildToolChanged(BuildTool.MAVEN));
        gradleTool.addActionListener(e -> onBuildToolChanged(BuildTool.GRADLE));

        JButton browse = new JButton("参照");
        browse.addActionListener(e -> {
            Path selected = UiUtils.chooseDirectory(this, "プロジェクトディレクトリを選択",
                    projectDir.getText().isBlank() ? null : Path.of(projectDir.getText()));
            if (selected != null) {
                applySelectedDirectory(selected);
            }
        });
        JPanel dirRow = new JPanel(new BorderLayout(8, 0));
        dirRow.add(projectDir, BorderLayout.CENTER);
        dirRow.add(browse, BorderLayout.EAST);

        JPanel toolRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolRow.add(mavenTool);
        toolRow.add(gradleTool);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints gbc = UiUtils.formConstraints();
        UiUtils.addFormRow(form, gbc, 0, "名前", name);
        UiUtils.addFormRow(form, gbc, 1, "プロジェクトディレクトリ", dirRow);
        UiUtils.addFormRow(form, gbc, 2, "ビルドツール", toolRow);
        UiUtils.addFormRow(form, gbc, 3, "ビルドコマンド", buildCommand);
        UiUtils.addFormRow(form, gbc, 4, "WAR パス", warPath);
        UiUtils.addFormRow(form, gbc, 5, "デプロイ名", deployName);
        UiUtils.addFormRow(form, gbc, 6, "projectName (launch.json)", launchProjectName);
        UiUtils.addFormRow(form, gbc, 7, "YAML 設定 (-y)", yamlConfig);
        UiUtils.addFormRow(form, gbc, 8, "アプリ URL", appUrl);

        JButton ok = new JButton("保存");
        JButton cancel = new JButton("キャンセル");
        ok.addActionListener(e -> {
            if (name.getText().isBlank() || projectDir.getText().isBlank()) {
                UiUtils.error(this, "名前とプロジェクトディレクトリは必須です。");
                return;
            }
            accepted = true;
            dispose();
        });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(ok);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(640, 520);
        setLocationRelativeTo(owner);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void applyTo(WarProject project) {
        project.setName(name.getText().trim());
        project.setProjectDir(projectDir.getText().trim());
        project.setBuildTool(selectedTool());
        project.setBuildCommand(buildCommand.getText().trim());
        project.setWarPath(warPath.getText().trim());
        project.setDeployName(deployName.getText().trim());
        project.setLaunchProjectName(launchProjectName.getText().trim());
        project.setYamlConfig(yamlConfig.getText().trim());
        project.setAppUrl(appUrl.getText().trim());
    }

    private void onBuildToolChanged(BuildTool next) {
        if (next == null || next == currentTool) {
            return;
        }
        if (isDefaultBuildCommand(currentTool, buildCommand.getText()) || buildCommand.getText().isBlank()) {
            buildCommand.setText(next.defaultBuildCommand());
        }
        if (isDefaultWarPath(currentTool, warPath.getText()) || warPath.getText().isBlank()) {
            warPath.setText(next.defaultWarPath());
        }
        currentTool = next;
        refreshLaunchPlaceholder();
        if (launchProjectName.getText().isBlank()) {
            suggestLaunchProjectName(projectDirPath());
        }
    }

    private void applySelectedDirectory(Path selected) {
        projectDir.setText(selected.toAbsolutePath().toString());
        if (name.getText().isBlank()) {
            name.setText(selected.getFileName().toString());
        }
        Optional<BuildTool> detected = BuildToolDetect.detect(selected);
        if (detected.isPresent() && detected.get() != selectedTool()) {
            if (detected.get() == BuildTool.GRADLE) {
                gradleTool.setSelected(true);
            } else {
                mavenTool.setSelected(true);
            }
            onBuildToolChanged(detected.get());
        } else if (detected.isPresent()) {
            suggestLaunchProjectName(selected);
        } else if (launchProjectName.getText().isBlank()) {
            suggestLaunchProjectName(selected);
        }
    }

    private void suggestLaunchProjectName(Path dir) {
        if (dir == null || !Files.isDirectory(dir) || !launchProjectName.getText().isBlank()) {
            return;
        }
        Optional<String> suggested = switch (selectedTool()) {
            case GRADLE -> GradleProjectName.read(dir);
            case MAVEN -> PomProjectName.read(dir);
        };
        suggested.ifPresent(launchProjectName::setText);
    }

    private void refreshLaunchPlaceholder() {
        launchProjectName.putClientProperty("JTextField.placeholderText", selectedTool().launchProjectNameHint());
    }

    private BuildTool selectedTool() {
        return gradleTool.isSelected() ? BuildTool.GRADLE : BuildTool.MAVEN;
    }

    private Path projectDirPath() {
        if (projectDir.getText().isBlank()) {
            return null;
        }
        return Path.of(projectDir.getText().trim());
    }

    private static boolean isDefaultBuildCommand(BuildTool tool, String value) {
        if (tool == null || value == null) {
            return false;
        }
        String trimmed = value.trim();
        return trimmed.equals(tool.defaultBuildCommand())
                || trimmed.equals("mvn -DskipTests package")
                || trimmed.equals("gradlew.bat build -x test")
                || trimmed.equals("./gradlew build -x test");
    }

    private static boolean isDefaultWarPath(BuildTool tool, String value) {
        if (tool == null || value == null) {
            return false;
        }
        String trimmed = value.trim().replace('\\', '/');
        return trimmed.equals(tool.defaultWarPath())
                || trimmed.equals("target/*.war")
                || trimmed.equals("build/libs/*.war");
    }
}
