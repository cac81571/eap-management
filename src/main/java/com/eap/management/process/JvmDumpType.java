package com.eap.management.process;

public enum JvmDumpType {
    THREAD_DUMP("thread-dump", "スレッドダンプ", "txt"),
    HEAP_HISTOGRAM("heap-histogram", "ヒープヒストグラム", "txt"),
    HEAP_DUMP("heap-dump", "ヒープダンプ", "hprof");

    private final String fileToken;
    private final String label;
    private final String extension;

    JvmDumpType(String fileToken, String label, String extension) {
        this.fileToken = fileToken;
        this.label = label;
        this.extension = extension;
    }

    public String fileToken() {
        return fileToken;
    }

    public String label() {
        return label;
    }

    public String extension() {
        return extension;
    }
}
