
package ma.eniad.app.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class FabriqueConnexion {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        try (InputStream input = FabriqueConnexion.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new RuntimeException(
                    "Fichier db.properties introuvable"
                );
            }

            Properties properties = new Properties();
            properties.load(input);

            URL = properties.getProperty("jdbc.url");
            USER = properties.getProperty("jdbc.user");
            PASSWORD = properties.getProperty("jdbc.password");

            if (URL == null || USER == null || PASSWORD == null) {
                throw new RuntimeException(
                    "Propriétés JDBC manquantes dans db.properties"
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                "Erreur de chargement de la configuration", e
            );
        }
    }


    public static Connection getConnection() {

    try {
        Class.forName("com.mysql.cj.jdbc.Driver");

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );

    } catch (ClassNotFoundException | SQLException e) {

        throw new DonneesException(
            "Impossible de se connecter à la base de données",
            e
        );
    }
}

}
