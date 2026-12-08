package supermercado.dataAccess;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDB {
    private static final String FILE = "connection.xml";

    private static ConnectionDB _instance;
    private static Connection con;

    private ConnectionDB() {
        ConnectionProperties properties = XMLManager.readXML(new ConnectionProperties(), FILE);
        try {
            con = DriverManager.getConnection(properties.getURL(), properties.getUser(), properties.getPassword());
        } catch (SQLException e) {
            e.printStackTrace();
            con = null;
        }
    }

    public static Connection getConnection() {
        try {
            if (_instance == null || con == null || con.isClosed()) {
                _instance = new ConnectionDB();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            con = null;
        }
        return con;
    }

    public static void close() {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            con = null;
            _instance = null;
        }
    }
}
