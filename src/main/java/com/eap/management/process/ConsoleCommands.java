package com.eap.management.process;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** 別コンソールでスクリプトを起動するためのコマンド組み立て。 */
public final class ConsoleCommands {
    private ConsoleCommands() {
    }

    public static List<String> launch(Path eapHome, Path script, List<String> scriptArgs) {
        if (eapHome == null) {
            throw new IllegalStateException("EAP ホームが未設定です");
        }
        if (Os.isWindows()) {
            return windows(eapHome, scriptArgs);
        }
        return unix(eapHome, script, scriptArgs);
    }

    /** 設定の EAP ホームでコンソールを開き、その下の {@code bin\standalone.bat} を起動する。 */
    static List<String> windows(Path eapHome, List<String> scriptArgs) {
        String home = eapHome.toAbsolutePath().normalize().toString();
        StringBuilder line = new StringBuilder();
        line.append("start \"EAP\" /D ").append(quoteForCmd(home));
        line.append(" cmd /k \"chcp 65001 >nul & call bin\\standalone.bat");
        if (scriptArgs != null) {
            for (String arg : scriptArgs) {
                if (arg == null || arg.isBlank()) {
                    continue;
                }
                line.append(' ').append(quoteForCmd(arg));
            }
        }
        line.append('"');

        List<String> command = new ArrayList<>();
        command.add("cmd.exe");
        command.add("/c");
        command.add(line.toString());
        return command;
    }

    static List<String> unix(Path workDir, Path script, List<String> scriptArgs) {
        Path terminal = firstExisting(
                Path.of("/usr/bin/x-terminal-emulator"),
                Path.of("/usr/bin/gnome-terminal"),
                Path.of("/usr/bin/xterm"));
        if (terminal == null) {
            throw new IllegalStateException("コンソール用ターミナルが見つかりません（x-terminal-emulator / gnome-terminal / xterm）");
        }
        return unixWithTerminal(terminal, workDir, script, scriptArgs);
    }

    /** テスト用: ターミナルパスを指定して Unix コマンドを組み立てる。 */
    static List<String> unixWithTerminal(Path terminal, Path workDir, Path script, List<String> scriptArgs) {
        String home = workDir == null
                ? script.toAbsolutePath().getParent().toString()
                : workDir.toAbsolutePath().normalize().toString();
        StringBuilder body = new StringBuilder();
        body.append("cd ").append(shellQuote(home)).append(" && ");
        body.append(shellQuote(script.toAbsolutePath().normalize().toString()));
        if (scriptArgs != null) {
            for (String arg : scriptArgs) {
                if (arg == null || arg.isBlank()) {
                    continue;
                }
                body.append(' ').append(shellQuote(arg));
            }
        }
        body.append("; exec bash");

        String name = terminal.getFileName().toString();
        List<String> command = new ArrayList<>();
        command.add(terminal.toString());
        if ("gnome-terminal".equals(name)) {
            command.add("--");
            command.add("bash");
            command.add("-lc");
            command.add(body.toString());
        } else {
            command.add("-e");
            command.add("bash");
            command.add("-lc");
            command.add(body.toString());
        }
        return command;
    }

    private static Path firstExisting(Path... candidates) {
        for (Path candidate : candidates) {
            if (candidate != null && Files.isExecutable(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static String quoteForCmd(String value) {
        if (value.indexOf(' ') < 0 && value.indexOf('"') < 0) {
            return value;
        }
        return '"' + value.replace("\"", "\\\"") + '"';
    }

    private static String shellQuote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }
}
