package com.example.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fournit les connexions JDBC à partir de db.properties (classpath). */
public final class FabriqueConnexion {

    private static String url;
    private static String user;
    private static String password;
    private static boolean charge = false;

    private FabriqueConnexion() {}

    private static synchronized void charger() {
        if (charge) {
            return;
        }
        try (InputStream in = FabriqueConnexion.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new DonneesException("Fichier db.properties introuvable dans le classpath.");
            }
            Properties p = new Properties();
            p.load(in);
            url = p.getProperty("db.url");
            user = p.getProperty("db.user");
            password = p.getProperty("db.password");
            Class.forName("com.mysql.cj.jdbc.Driver");
            charge = true;
        } catch (IOException e) {
            throw new DonneesException("Impossible de lire db.properties.", e);
        } catch (ClassNotFoundException e) {
            throw new DonneesException("Pilote MySQL introuvable (mysql-connector-j).", e);
        }
    }

    /** Ouvre une nouvelle connexion. L'appelant doit la fermer (try-with-resources). */
    public static Connection obtenir() throws SQLException {
        charger();
        return DriverManager.getConnection(url, user, password);
    }
}
