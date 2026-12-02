package com.github.mariambarakzai;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws Exception {
        Path datei = new BackupService().backup();
        System.out.println("Backup erstellt: " + datei.toAbsolutePath());
        System.out.println("Groesse: " + Files.size(datei) / 1024 + " KB");
    }
}