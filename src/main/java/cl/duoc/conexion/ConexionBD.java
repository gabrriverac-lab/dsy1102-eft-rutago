package cl.duoc.conexion;

import  java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLDataException;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/rutago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "TU_NUEVA_CLAVE"; //CLAVE DE MI PC, CAMBIAR EN CASO DE SER NECESARIO


    private ConexionBD(){
    }


    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
