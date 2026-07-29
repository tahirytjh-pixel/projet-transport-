package com.transport.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestion centralisee de la connexion JDBC.
 * Les parametres sont lus depuis src/main/resources/db.properties.
 */
public final class ConnexionBD {

    private static String url;
    private static String user;
    private static String password;
    private static boolean initialise = false;

    private ConnexionBD() {}

    private static synchronized void init() {
        if (initialise) return;
        Properties props = new Properties();
        try (InputStream in = ConnexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception e) {
            System.err.println("Impossible de lire db.properties, utilisation des valeurs par defaut : " + e.getMessage());
        }
        url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/transport_marchandises?useSSL=false&serverTimezone=UTC");
        user = props.getProperty("db.user", "root");
        password = props.getProperty("db.password", "");
        initialise = true;
    }

    public static Connection getConnection() throws SQLException {
        init();
        // Essaie le driver MySQL Connector/J, puis le driver MariaDB Connector/J.
        // Les deux sont compatibles avec un serveur MySQL ou MariaDB.
        boolean driverTrouve = false;
        for (String driverClass : new String[]{"com.mysql.cj.jdbc.Driver", "org.mariadb.jdbc.Driver"}) {
            try {
                Class.forName(driverClass);
                driverTrouve = true;
                break;
            } catch (ClassNotFoundException ignored) {
                // on essaie le suivant
            }
        }
        if (!driverTrouve) {
            throw new SQLException("Aucun driver JDBC trouve. Ajoutez mysql-connector-j (ou mariadb-java-client) au classpath (voir lib/).");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
