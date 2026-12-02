package com.github.mariambarakzai;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        BackupService service = new BackupService();

        Path datei = service.backup();
        System.out.println("Backup erstellt: " + datei.getFileName());
        System.out.println("Groesse: " + Files.size(datei) / 1024 + " KB");

        List<Path> geloescht = service.cleanup(Config.KEEP_BACKUPS);
        for (Path alt : geloescht) {
            System.out.println("Alte Sicherung geloescht: " + alt.getFileName());
        }
        System.out.println("Aufgeraeumt, behalten werden die letzten "
                + Config.KEEP_BACKUPS + " Sicherungen.");
    }
}