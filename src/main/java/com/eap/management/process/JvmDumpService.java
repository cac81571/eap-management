package com.eap.management.process;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.eap.management.config.ConfigStore;

public class JvmDumpService {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final Duration TEXT_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration HEAP_TIMEOUT = Duration.ofMinutes(5);

    private final ProcessService processes;

    public JvmDumpService(ProcessService processes) {
        this.processes = processes;
    }

    public static Path dumpsDirectory() {
        return ConfigStore.defaultFile().getParent().resolve("jvm-dumps");
    }

    public Path ensureDumpsDirectory() throws IOException {
        Path dir = dumpsDirectory();
        Files.createDirectories(dir);
        return dir;
    }

    public List<Path> dump(long pid, String deployedProjectName, Collection<JvmDumpType> types, LogListener log)
            throws IOException, InterruptedException {
        return dump(pid, deployedProjectName, types, null, log);
    }

    public List<Path> dump(long pid, String deployedProjectName, Collection<JvmDumpType> types, String timestamp,
                           LogListener log) throws IOException, InterruptedException {
        if (pid <= 0) {
            throw new IOException("EAP の PID が取得できていません");
        }
        if (types == null || types.isEmpty()) {
            throw new IOException("出力するログを選択してください");
        }
        Path jcmd = resolveJcmd();
        Path dir = ensureDumpsDirectory();
        String stamp = timestamp == null || timestamp.isBlank()
                ? LocalDateTime.now().format(TIMESTAMP)
                : timestamp.trim();
        String project = sanitizeName(deployedProjectName);
        List<Path> written = new ArrayList<>();
        log.append("JVM", "JVM ログを出力します (PID " + pid + ")");
        for (JvmDumpType type : ordered(types)) {
            Path file = dir.resolve(fileName(project, type, stamp));
            dumpOne(jcmd, pid, type, file, log);
            written.add(file);
        }
        return written;
    }

    /** ダイアログ表示用のタイムスタンプ（実行時と揃える）。 */
    public static String newTimestamp() {
        return LocalDateTime.now().format(TIMESTAMP);
    }

    private static List<JvmDumpType> ordered(Collection<JvmDumpType> types) {
        List<JvmDumpType> ordered = new ArrayList<>();
        for (JvmDumpType type : JvmDumpType.values()) {
            if (types.contains(type)) {
                ordered.add(type);
            }
        }
        return ordered;
    }

    public static String fileName(String projectName, JvmDumpType type, String timestamp) {
        String stamp = timestamp == null || timestamp.isBlank() ? "unknown" : timestamp.trim();
        String base = type.fileToken() + "_" + stamp + "." + type.extension();
        if (projectName == null || projectName.isBlank()) {
            return base;
        }
        return projectName + "_" + base;
    }

    public static String sanitizeName(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        String cleaned = name.trim().replaceAll("[\\\\/:*?\"<>|\\s]+", "_");
        return cleaned.replaceAll("^_+|_+$", "");
    }

    static List<String> commandArgs(Path jcmd, long pid, JvmDumpType type, Path outputFile) {
        List<String> args = new ArrayList<>();
        args.add(jcmd.toAbsolutePath().toString());
        args.add(Long.toString(pid));
        switch (type) {
            case THREAD_DUMP -> args.add("Thread.print");
            case HEAP_HISTOGRAM -> args.add("GC.class_histogram");
            case HEAP_DUMP -> {
                args.add("GC.heap_dump");
                args.add(outputFile.toAbsolutePath().normalize().toString());
            }
        }
        return args;
    }

    Path resolveJcmd() throws IOException {
        List<Path> candidates = new ArrayList<>();
        String javaHome = System.getenv("JAVA_HOME");
        if (javaHome != null && !javaHome.isBlank()) {
            candidates.add(Path.of(javaHome, "bin", jcmdFileName()));
        }
        String runtimeHome = System.getProperty("java.home");
        if (runtimeHome != null && !runtimeHome.isBlank()) {
            Path home = Path.of(runtimeHome);
            candidates.add(home.resolve("bin").resolve(jcmdFileName()));
            if (home.getParent() != null) {
                candidates.add(home.getParent().resolve("bin").resolve(jcmdFileName()));
            }
        }
        for (Path candidate : candidates) {
            if (candidate != null && Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        Path fromPath = findOnPath();
        if (fromPath != null) {
            return fromPath;
        }
        throw new IOException("jcmd が見つかりません。JDK の bin に PATH を通すか JAVA_HOME を設定してください。");
    }

    private void dumpOne(Path jcmd, long pid, JvmDumpType type, Path outputFile, LogListener log)
            throws IOException, InterruptedException {
        Files.createDirectories(outputFile.getParent());
        List<String> command = commandArgs(jcmd, pid, type, outputFile);
        Duration timeout = type == JvmDumpType.HEAP_DUMP ? HEAP_TIMEOUT : TEXT_TIMEOUT;
        log.append("JVM", type.label() + " を取得します -> " + outputFile.getFileName());
        Map<String, String> env = new LinkedHashMap<>();
        CommandResult result;
        if (type == JvmDumpType.HEAP_DUMP) {
            result = processes.run(command, null, env, "JVM", log, timeout);
            if (!Files.isRegularFile(outputFile)) {
                throw new IOException("ヒープダンプファイルが作成されませんでした: " + outputFile);
            }
        } else {
            result = processes.runRedirectOutput(command, null, env, outputFile, "JVM", log, timeout);
        }
        if (!result.succeeded()) {
            throw new IOException(type.label() + " の取得に失敗しました (exit=" + result.exitCode() + ")");
        }
        log.append("JVM", type.label() + " を保存しました: " + outputFile.toAbsolutePath());
    }

    private static String jcmdFileName() {
        return Os.isWindows() ? "jcmd.exe" : "jcmd";
    }

    private static Path findOnPath() {
        String path = System.getenv("PATH");
        if (path == null || path.isBlank()) {
            return null;
        }
        String separator = Os.isWindows() ? ";" : ":";
        String exe = jcmdFileName();
        for (String entry : path.split(separator)) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            Path candidate = Path.of(entry.trim(), exe);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            if (Os.isWindows()) {
                Path withoutExt = Path.of(entry.trim(), "jcmd");
                if (Files.isRegularFile(withoutExt)) {
                    return withoutExt;
                }
            }
        }
        return null;
    }
}
