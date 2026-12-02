package com.github.mariambarakzai;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RestoreVerifier {

    public record Ergebnis(String tabelle, long zeilenOriginal, long zeilenKopie,
                           boolean checksummeGleich) {
        public boolean ok() {
            return zeilenOriginal >= 0 && zeilenOriginal == zeilenKopie && checksummeGleich;
        }
    }

    public List<Ergebnis> vergleiche(String originalDb, String kopieDb) throws SQLException {
        pruefeName(originalDb);
        pruefeName(kopieDb);

        List<Ergebnis> ergebnisse = new ArrayList<>();
        try (Connection con = DriverManager.getConnection(
                Config.JDBC_SERVER_URL, Config.DB_USER, Config.DB_PASSWORD)) {

            List<String> tabOriginal = tabellen(con, originalDb);
            List<String> tabKopie = tabellen(con, kopieDb);

            Set<String> alle = new LinkedHashSet<>(tabOriginal);
            alle.addAll(tabKopie);

            for (String t : alle) {
                pruefeName(t);
                long zo = tabOriginal.contains(t) ? zaehle(con, originalDb, t) : -1;
                long zk = tabKopie.contains(t) ? zaehle(con, kopieDb, t) : -1;
                boolean gleich = zo >= 0 && zk >= 0
                        && checksumme(con, originalDb, t) == checksumme(con, kopieDb, t);
                ergebnisse.add(new Ergebnis(t, zo, zk, gleich));
            }
        }
        return ergebnisse;
    }

    public boolean drucke(List<Ergebnis> ergebnisse) {
        System.out.printf("%-14s %16s %14s %12s  %s%n",
                "Tabelle", "Zeilen Original", "Zeilen Kopie", "Checksumme", "Ergebnis");
        boolean alleOk = true;
        for (Ergebnis e : ergebnisse) {
            System.out.printf("%-14s %16d %14d %12s  %s%n",
                    e.tabelle(), e.zeilenOriginal(), e.zeilenKopie(),
                    e.checksummeGleich() ? "gleich" : "verschieden",
                    e.ok() ? "OK" : "FEHLER");
            alleOk &= e.ok();
        }
        System.out.println();
        System.out.println(alleOk ? "RESTORE-TEST: OK" : "RESTORE-TEST: FEHLER");
        return alleOk;
    }

    private List<String> tabellen(Connection con, String db) throws SQLException {
        List<String> liste = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT table_name FROM information_schema.tables "
                        + "WHERE table_schema = ? AND table_type = 'BASE TABLE' "
                        + "ORDER BY table_name")) {
            ps.setString(1, db);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(rs.getString(1));
                }
            }
        }
        return liste;
    }

    private long zaehle(Connection con, String db, String tabelle) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) FROM `" + db + "`.`" + tabelle + "`")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private long checksumme(Connection con, String db, String tabelle) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "CHECKSUM TABLE `" + db + "`.`" + tabelle + "`")) {
            rs.next();
            return rs.getLong(2);
        }
    }

    private void pruefeName(String name) {
        if (!name.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("Ungueltiger Name: " + name);
        }
    }
}