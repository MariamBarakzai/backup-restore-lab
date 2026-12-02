package com.github.mariambarakzai;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;
import java.util.stream.Stream;

public class RestoreService {

    public Path latestBackup() throws IOException {
        try (Stream<Path> files = Files.list(Config.BACKUP_DIR)) {
            return files
                    .filter(f -> f.getFileName().toString().startsWith(Config.DB_NAME + "_"))
                    .filter(f -> f.getFileName().toString().endsWith(".sql"))
                    .max(Comparator.comparing(f -> f.getFileName().toString()))
                    .orElseThrow(() -> new IOException("Keine Sicherung gefunden"));
        }
    }

    public void restore(Path dump, String zielDb)
            throws IOException, InterruptedException, SQLException {

        if (!zielDb.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("Ungueltiger Datenbankname: " + zielDb);
        }
        if (zielDb.equals(Config.DB_NAME)) {
            throw new IllegalArgumentException(
                    "Restore in die echte Datenbank " + Config.DB_NAME + " ist gesperrt");
        }
        if (Files.size(dump) == 0) {
            throw new IOException("Die Sicherung ist leer: " + dump.getFileName());
        }

        try (Connection con = DriverManager.getConnection(
                Config.JDBC_SERVER_URL, Config.DB_USER, Config.DB_PASSWORD);
             Statement st = con.createStatement()) {
            st.executeUpdate("DROP DATABASE IF EXISTS `" + zielDb + "`");
            st.executeUpdate("CREATE DATABASE `" + zielDb + "` DEFAULT CHARACTER SET utf8mb4");
        }

        ProcessBuilder pb = new ProcessBuilder(
                Config.MYSQL_BIN + "\\mysql.exe",
                "-u", Config.DB_USER,
                zielDb);
        pb.environment().put("MYSQL_PWD", Config.DB_PASSWORD);
        pb.redirectInput(dump.toFile());
        pb.redirectErrorStream(true);

        Process p = pb.start();
        String ausgabe = new String(p.getInputStream().readAllBytes()).trim();
        int exitCode = p.waitFor();

        if (exitCode != 0) {
            throw new IOException("Import fehlgeschlagen (Exit-Code "
                    + exitCode + "): " + ausgabe);
        }
    }
}