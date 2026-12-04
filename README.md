# Backup Restore Lab

Ein Java-Projekt zu **Dump und Import** mit MariaDB. Das Programm sichert eine Datenbank mit `mysqldump`, räumt alte Sicherungen auf, spielt die neueste Sicherung in eine Testdatenbank zurück und prüft, ob die Kopie mit dem Original übereinstimmt.

Als Datenbank dient `webshop_search` aus dem Projekt [webshop-search-lab](https://github.com/MariamBarakzai/webshop-search-lab) mit 300.000 Produkten.

## Ablauf

1. **Backup:** `mysqldump` schreibt die Sicherung mit Datum und Uhrzeit im Dateinamen, zum Beispiel `webshop_search_2026-12-02_22-49-25.sql`.
2. **Aufräumen:** Es bleiben nur die 7 neuesten Sicherungen, ältere werden gelöscht.
3. **Restore:** Die neueste Sicherung wird in die Testdatenbank `webshop_restore_test` eingespielt.
4. **Prüfung:** Pro Tabelle werden Zeilenanzahl und Prüfsumme (`CHECKSUM TABLE`) von Original und Kopie verglichen.

## Ergebnis

```
Backup erstellt: webshop_search_2026-12-02_22-49-25.sql (17782 KB)
Spiele zurueck: webshop_search_2026-12-02_22-49-25.sql

Tabelle         Zeilen Original   Zeilen Kopie   Checksumme  Ergebnis
produkt                  300000         300000       gleich  OK

RESTORE-TEST: OK
```

## Funktioniert der Prüfer auch bei einem Fehler?

Ein Prüfer, der nie einen Fehler meldet, ist nutzlos. Deshalb wurde in der Kopie absichtlich eine Zeile gelöscht (`DELETE FROM webshop_restore_test.produkt WHERE produkt_id = 1;`). Danach meldet `VerifyMain`:

```
Tabelle         Zeilen Original   Zeilen Kopie   Checksumme  Ergebnis
produkt                  300000         299999  verschieden  FEHLER

RESTORE-TEST: FEHLER
```

Ein erneuter Lauf von `Main` baut die Testdatenbank aus der Sicherung neu auf, und der Test steht wieder auf `OK`.

## Entscheidungen im Entwurf

| Entscheidung | Warum |
|---|---|
| Eigener Benutzer `backup_user` statt `root` | Least Privilege: Er darf nur auf `webshop_search` und die Testdatenbank zugreifen. |
| Passwort über die Umgebungsvariable `MYSQL_PWD` | Es steht nicht im Befehl und ist dort nicht sichtbar. |
| Dump ohne `--databases` | Die Sicherung enthält kein `CREATE DATABASE` und lässt sich deshalb in eine Datenbank mit anderem Namen einspielen. |
| `--single-transaction` | Alle Tabellen werden in einem einheitlichen Stand gesichert, auch wenn gleichzeitig Daten geändert werden. |
| Fehlgeschlagenes Backup wird gelöscht | Eine halbe Datei sieht sonst wie ein gutes Backup aus. |
| Aufräumen nur nach erfolgreichem Backup | Ein kaputter Lauf darf keine guten Sicherungen verdrängen. |
| Sortierung nach Dateiname | Das Format `yyyy-MM-dd_HH-mm-ss` sortiert alphabetisch wie zeitlich und ändert sich beim Kopieren nicht. |
| Restore in die echte Datenbank gesperrt | Der Import beginnt mit `DROP DATABASE`, ein Tippfehler würde die echten Daten löschen. |
| Datenbankname wird geprüft | Er wird in SQL eingebaut. Nur Buchstaben, Ziffern und `_` sind erlaubt. |
| `backups/` steht in `.gitignore` | Die Sicherungen enthalten alle Daten im Klartext. |

## Einrichtung

1. MariaDB starten (zum Beispiel mit XAMPP).
2. Die Datenbank `webshop_search` mit Indizes aus dem Projekt [webshop-search-lab](https://github.com/MariamBarakzai/webshop-search-lab) anlegen (`01_setup.sql` und `02_indexes.sql`).
3. Den Benutzer anlegen, als Administrator:
   ```
   mysql -u root -p < sql/01_backup_user.sql
   ```
4. Das Maven-Projekt öffnen und `Main` starten.

Die Einstellungen lassen sich über Umgebungsvariablen ändern: `MYSQL_BIN` (Ordner mit `mysqldump.exe` und `mysql.exe`, Standard `C:\xampp\mysql\bin`), `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `BACKUP_DIR` und `RESTORE_DB`. Das Passwort im Code und in `sql/01_backup_user.sql` ist ein Beispielwert für eine lokale Übungsdatenbank und darf in einem echten System nie so verwendet werden.

## Grenzen

- Das Programm muss von Hand oder über die Windows-Aufgabenplanung gestartet werden, einen eigenen Zeitplan gibt es nicht.
- Der Vergleich passt direkt nach dem Backup. Werden im Original danach Daten geändert, zeigt der Prüfer zu Recht `FEHLER`.
- Es ist auf Windows mit XAMPP ausgelegt, die Pfade enden auf `.exe`.

## Autorin

Mariam Barakzai, Informatik an der HTL