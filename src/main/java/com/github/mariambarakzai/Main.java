package com.github.mariambarakzai;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) throws Exception {
        Process p = new ProcessBuilder(Config.MYSQL_BIN + "\\mysqldump.exe", "--version")
                .redirectErrorStream(true)
                .start();
        System.out.println(new String(p.getInputStream().readAllBytes()).trim());
        System.out.println("Exit-Code: " + p.waitFor());

        try (Connection con = DriverManager.getConnection(
                Config.JDBC_URL, Config.DB_USER, Config.DB_PASSWORD);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM produkt")) {
            rs.next();
            System.out.println("Verbindung steht, Produkte: " + rs.getInt(1));
        }
    }
}