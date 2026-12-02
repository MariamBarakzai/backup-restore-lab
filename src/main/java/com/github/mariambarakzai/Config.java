package com.github.mariambarakzai;

import java.nio.file.Path;

public final class Config {

    static final String MYSQL_BIN = env("MYSQL_BIN", "C:\\xampp\\mysql\\bin");
    static final String DB_NAME = env("DB_NAME", "webshop_search");
    static final String DB_USER = env("DB_USER", "backup_user");
    static final String DB_PASSWORD = env("DB_PASSWORD", "backup123");
    static final String JDBC_URL = "jdbc:mariadb://localhost:3306/" + DB_NAME;
    static final Path BACKUP_DIR = Path.of(env("BACKUP_DIR", "backups"));
    static final int KEEP_BACKUPS = 7;
    static final String JDBC_SERVER_URL = "jdbc:mariadb://localhost:3306/";
    static final String RESTORE_DB = env("RESTORE_DB", "webshop_restore_test");

    private Config() {
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }
}