package com.eap.management.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class JvmDumpServiceTest {
    @Test
    void fileNameIncludesProjectWhenPresent() {
        assertEquals("shop_thread-dump_20261114-091500.txt",
                JvmDumpService.fileName("shop", JvmDumpType.THREAD_DUMP, "20261114-091500"));
        assertEquals("heap-histogram_20261114-091500.txt",
                JvmDumpService.fileName("", JvmDumpType.HEAP_HISTOGRAM, "20261114-091500"));
        assertEquals("probe_heap-dump_20261114-091500.hprof",
                JvmDumpService.fileName("probe", JvmDumpType.HEAP_DUMP, "20261114-091500"));
    }

    @Test
    void sanitizeNameRemovesPathUnsafeCharacters() {
        assertEquals("my_app", JvmDumpService.sanitizeName(" my/app "));
        assertEquals("", JvmDumpService.sanitizeName("   "));
    }

    @Test
    void commandArgsForEachDumpType() {
        Path jcmd = Path.of("C:/jdk/bin/jcmd.exe");
        Path hprof = Path.of("C:/tmp/out.hprof");
        assertEquals(List.of(jcmd.toAbsolutePath().toString(), "4242", "Thread.print"),
                JvmDumpService.commandArgs(jcmd, 4242, JvmDumpType.THREAD_DUMP, hprof));
        assertEquals(List.of(jcmd.toAbsolutePath().toString(), "4242", "GC.class_histogram"),
                JvmDumpService.commandArgs(jcmd, 4242, JvmDumpType.HEAP_HISTOGRAM, hprof));
        List<String> heap = JvmDumpService.commandArgs(jcmd, 4242, JvmDumpType.HEAP_DUMP, hprof);
        assertEquals(jcmd.toAbsolutePath().toString(), heap.get(0));
        assertEquals("4242", heap.get(1));
        assertEquals("GC.heap_dump", heap.get(2));
        assertTrue(heap.get(3).replace('\\', '/').endsWith("/out.hprof")
                || heap.get(3).endsWith("out.hprof"));
    }
}
