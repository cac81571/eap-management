package com.eap.management.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalLong;

import org.junit.jupiter.api.Test;

class ListeningPidTest {
    @Test
    void parsesWindowsNetstatListeningLine() {
        String output = """
                  Proto  Local Address          Foreign Address        State           PID
                  TCP    0.0.0.0:135            0.0.0.0:0              LISTENING       1232
                  TCP    0.0.0.0:9990           0.0.0.0:0              LISTENING       24680
                  TCP    127.0.0.1:8080         0.0.0.0:0              LISTENING       1111
                """;
        assertEquals(24680L, ListeningPid.parseWindowsNetstat(output, 9990).orElse(-1));
        assertTrue(ListeningPid.parseWindowsNetstat(output, 9999).isEmpty());
    }

    @Test
    void parsesUnixSsUsers() {
        String output = """
                State  Recv-Q Send-Q Local Address:Port  Peer Address:Port Process
                LISTEN 0      50           *:9990             *:*    users:(("java",pid=4242,fd=412))
                """;
        assertEquals(4242L, ListeningPid.parseUnixSs(output, 9990).orElse(-1));
    }

    @Test
    void parsesUnixLsofPidOnly() {
        OptionalLong pid = ListeningPid.parseUnixLsof("4242\n");
        assertEquals(4242L, pid.orElse(-1));
    }
}
