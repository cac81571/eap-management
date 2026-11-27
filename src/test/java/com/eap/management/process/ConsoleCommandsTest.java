package com.eap.management.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class ConsoleCommandsTest {
    @Test
    void windowsUsesEapHomeAndBinStandalone() {
        Path home = Path.of("C:/jboss/jboss-eap-8.1");
        List<String> command = ConsoleCommands.windows(home, List.of("-c", "standalone.xml"));

        assertEquals(3, command.size());
        assertEquals("cmd.exe", command.get(0));
        assertEquals("/c", command.get(1));
        String line = command.get(2);
        String homeAbs = home.toAbsolutePath().normalize().toString();
        assertEquals(
                "start \"EAP\" /D " + homeAbs
                        + " cmd /k \"chcp 65001 >nul & call bin\\standalone.bat -c standalone.xml\"",
                line);
    }

    @Test
    void unixWithGnomeTerminalUsesDoubleDash() {
        Path home = Path.of("opt", "eap");
        Path script = home.resolve("bin").resolve("standalone.sh");
        Path terminal = Path.of("usr", "bin", "gnome-terminal");
        List<String> command = ConsoleCommands.unixWithTerminal(terminal, home, script, List.of("-c", "standalone.xml"));

        assertEquals(terminal.toString(), command.get(0));
        assertEquals("--", command.get(1));
        assertEquals("bash", command.get(2));
        assertEquals("-lc", command.get(3));
        String body = command.get(4);
        String quotedHome = "'" + home.toAbsolutePath().normalize() + "'";
        assertTrue(body.contains("cd " + quotedHome), body);
        assertTrue(body.contains("standalone.sh"), body);
        assertTrue(body.contains("-c"), body);
        assertTrue(body.contains("standalone.xml"), body);
        assertTrue(body.endsWith("; exec bash"), body);
    }

    @Test
    void unixWithXtermUsesDashE() {
        Path home = Path.of("opt", "eap");
        Path script = home.resolve("bin").resolve("standalone.sh");
        Path terminal = Path.of("usr", "bin", "xterm");
        List<String> command = ConsoleCommands.unixWithTerminal(terminal, home, script, List.of());
        assertEquals(terminal.toString(), command.get(0));
        assertEquals("-e", command.get(1));
        assertEquals("bash", command.get(2));
        assertEquals("-lc", command.get(3));
    }
}
