package com.eap.management.process;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** OS の待ち受けポートから PID を解決する。 */
public final class ListeningPid {
    private static final Pattern WINDOWS_NETSTAT = Pattern.compile(
            "^\\s*TCP\\s+\\S+:(\\d+)\\s+\\S+\\s+LISTENING\\s+(\\d+)\\s*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern UNIX_SS = Pattern.compile(
            "pid=(\\d+)",
            Pattern.CASE_INSENSITIVE);

    private ListeningPid() {
    }

    public static OptionalLong find(int port) {
        if (port < 1 || port > 65535) {
            return OptionalLong.empty();
        }
        try {
            if (Os.isWindows()) {
                return parseWindowsNetstat(run(java.util.List.of("netstat", "-ano", "-p", "tcp")), port);
            }
            OptionalLong fromSs = parseUnixSs(run(java.util.List.of("ss", "-lptn", "sport = :" + port)), port);
            if (fromSs.isPresent()) {
                return fromSs;
            }
            return parseUnixLsof(run(java.util.List.of("lsof", "-nP", "-iTCP:" + port, "-sTCP:LISTEN", "-t")));
        } catch (Exception e) {
            return OptionalLong.empty();
        }
    }

    static OptionalLong parseWindowsNetstat(String output, int port) {
        if (output == null || output.isBlank()) {
            return OptionalLong.empty();
        }
        String wanted = String.valueOf(port);
        for (String line : output.split("\\R")) {
            Matcher matcher = WINDOWS_NETSTAT.matcher(line.trim());
            if (!matcher.matches()) {
                continue;
            }
            if (!wanted.equals(matcher.group(1))) {
                continue;
            }
            try {
                long pid = Long.parseLong(matcher.group(2));
                if (pid > 0) {
                    return OptionalLong.of(pid);
                }
            } catch (NumberFormatException ignored) {
                // next line
            }
        }
        return OptionalLong.empty();
    }

    static OptionalLong parseUnixSs(String output, int port) {
        if (output == null || output.isBlank()) {
            return OptionalLong.empty();
        }
        String needle = ":" + port;
        for (String line : output.split("\\R")) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (!lower.contains("listen") || !line.contains(needle)) {
                continue;
            }
            Matcher matcher = UNIX_SS.matcher(line);
            if (matcher.find()) {
                try {
                    long pid = Long.parseLong(matcher.group(1));
                    if (pid > 0) {
                        return OptionalLong.of(pid);
                    }
                } catch (NumberFormatException ignored) {
                    // next
                }
            }
        }
        return OptionalLong.empty();
    }

    static OptionalLong parseUnixLsof(String output) {
        if (output == null || output.isBlank()) {
            return OptionalLong.empty();
        }
        for (String line : output.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                long pid = Long.parseLong(trimmed);
                if (pid > 0) {
                    return OptionalLong.of(pid);
                }
            } catch (NumberFormatException ignored) {
                // next
            }
        }
        return OptionalLong.empty();
    }

    private static String run(java.util.List<String> command) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        byte[] bytes = process.getInputStream().readAllBytes();
        if (!process.waitFor(3, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            return "";
        }
        Charset charset = Os.isWindows() ? Charset.forName("MS932") : StandardCharsets.UTF_8;
        return new String(bytes, charset);
    }
}
