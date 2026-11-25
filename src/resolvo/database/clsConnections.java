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
    private String DBDriver="com.mysql.jdbc.Driver";
    
    public Connection setConnection(Connection conn, String DBUsername,String DBPassword)
    {
        try
        {
            Class.forName(DBDriver);
            conn=DriverManager.getConnection("jdbc:mysql://localhost:3306/resolvo_db","root","");
        }
        catch(ClassNotFoundException e)
        {
            System.err.println("Failed to load database driver.");
        }
        catch(SQLException e)
        {
           System.err.println("Error SQL"); 
        }
        
        
        return conn;
    }
    
}
