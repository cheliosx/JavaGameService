package com.chelios.setup;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 初始化引导文件路径。完成向导后写入 {@code config/bootstrap.yml} 与 {@code config/.initialized}。
 */
public final class BootstrapFiles {

    public static final Path CONFIG_DIR = Path.of(System.getProperty("user.dir"), "config")
            .toAbsolutePath().normalize();
    public static final Path CONFIG_FILE = CONFIG_DIR.resolve("bootstrap.yml");
    public static final Path INITIALIZED_MARKER = CONFIG_DIR.resolve(".initialized");

    private BootstrapFiles() {
    }

    public static boolean initialized() {
        return Files.isRegularFile(INITIALIZED_MARKER);
    }
}
