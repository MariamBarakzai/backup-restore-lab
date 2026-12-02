package com.github.mariambarakzai;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        BackupService backup = new BackupService();
        RestoreService restore = new RestoreService();

        Path datei = backup.backup();
        System.out.println("Backup erstellt: " + datei.getFileName()
                + " (" + Files.size(datei) / 1024 + " KB)");

        List<Path> geloescht = backup.cleanup(Config.KEEP_BACKUPS);
        for (Path alt : geloescht) {
            System.out.println("Alte Sicherung geloescht: " + alt.getFileName());
        }

        Path neueste = restore.latestBackup();
        System.out.println("Spiele zurueck: " + neueste.getFileName());
        restore.restore(neueste, Config.RESTORE_DB);

        try (Connection con = DriverManager.getConnection(
                Config.JDBC_SERVER_URL + Config.RESTORE_DB,
                Config.DB_USER, Config.DB_PASSWORD);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM produkt")) {
            rs.next();
            System.out.println("Produkte in " + Config.RESTORE_DB + ": " + rs.getInt(1));
        }
    }
}