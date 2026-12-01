
package model;

import util.DBConnector;
import java.sql.Connection;
import java.sql.SQLException;

public class MainMenuModel {

    public String checkDatabaseConnection() {

        try (Connection connection = DBConnector.getConnection()) {

            if (connection.isValid(3)) {
                return "Connected to G15_consign database.";
            }

            return "Connection could not be validated.";

        } catch (SQLException e) {
            return "Database connection failed: " + e.getMessage();
        }
    }
}
