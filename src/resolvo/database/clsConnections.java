/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package resolvo.database;


import java.sql.*;
/**
 *
 * @author acer
 */
public class clsConnections {
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    public Connection setConnection() {
        try {
            Class.forName(DB_DRIVER);
            return DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword()
            );
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load the MySQL database driver.");
        } catch (SQLException e) {
            System.err.println("Could not connect to the database: " + e.getMessage());
        }

        return null;
    }
    
}
