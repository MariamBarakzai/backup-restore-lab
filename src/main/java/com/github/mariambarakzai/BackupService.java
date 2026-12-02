package com.github.mariambarakzai;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupService {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public Path backup() throws IOException, InterruptedException {
        Files.createDirectories(Config.BACKUP_DIR);

        String name = Config.DB_NAME + "_" + LocalDateTime.now().format(STAMP) + ".sql";
        Path target = Config.BACKUP_DIR.resolve(name);

        ProcessBuilder pb = new ProcessBuilder(
                Config.MYSQL_BIN + "\\mysqldump.exe",
                "-u", Config.DB_USER,
                "--single-transaction",
                "--routines",
                "--events",
                Config.DB_NAME);
        pb.environment().put("MYSQL_PWD", Config.DB_PASSWORD);
        pb.redirectOutput(target.toFile());

        Process p = pb.start();
        String meldung = new String(p.getErrorStream().readAllBytes()).trim();
        int exitCode = p.waitFor();

        if (exitCode != 0) {
            Files.deleteIfExists(target);
            throw new IOException("mysqldump fehlgeschlagen (Exit-Code "
                    + exitCode + "): " + meldung);
        }
        if (!meldung.isEmpty()) {
            System.out.println("Hinweis von mysqldump: " + meldung);
        }
        return target;
    }
}