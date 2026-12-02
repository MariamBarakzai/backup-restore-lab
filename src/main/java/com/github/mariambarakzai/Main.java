package com.github.mariambarakzai;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        BackupService backup = new BackupService();
        RestoreService restore = new RestoreService();
        RestoreVerifier verifier = new RestoreVerifier();

        Path datei = backup.backup();
        System.out.println("Backup erstellt: " + datei.getFileName()
                + " (" + Files.size(datei) / 1024 + " KB)");

        List<Path> geloescht = backup.cleanup(Config.KEEP_BACKUPS);
        for (Path alt : geloescht) {
            System.out.println("Alte Sicherung geloescht: " + alt.getFileName());
        }

        Path neueste = restore.latestBackup();
        System.out.println("Spiele zurueck: " + neueste.getFileName() + "\n");
        restore.restore(neueste, Config.RESTORE_DB);

        boolean ok = verifier.drucke(verifier.vergleiche(Config.DB_NAME, Config.RESTORE_DB));
        if (!ok) {
            System.exit(1);
        }
    }
}