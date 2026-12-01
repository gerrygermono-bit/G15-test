import util.DBConnector;
import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        try (Connection conn = DBConnector.getConnection()) {

            System.out.println("================================");
            System.out.println("DATABASE CONNECTION SUCCESSFUL!");
            System.out.println("Connected to: " +
                    conn.getCatalog());
            System.out.println("================================");

        } catch (SQLException e) {

            System.out.println("DATABASE CONNECTION FAILED!");
            System.out.println(e.getMessage());

        }
    }
}