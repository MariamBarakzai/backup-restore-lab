package com.github.mariambarakzai;

public class VerifyMain {

    public static void main(String[] args) throws Exception {
        RestoreVerifier verifier = new RestoreVerifier();
        boolean ok = verifier.drucke(verifier.vergleiche(Config.DB_NAME, Config.RESTORE_DB));
        if (!ok) {
            System.exit(1);
        }
    }
}