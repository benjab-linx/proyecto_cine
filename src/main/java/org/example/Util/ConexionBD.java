package org.example.Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//esta clase se centra en conectarse a my sql con las credenciales
public class ConexionBD {
    private static final String url="jdbc:mysql://localhost:3306/cineventas?useSSL=false&serverTimezone=UTC";
    private static final String Usuario="root";//el usuario es root
    private static final String Clave="root_1234";//la clave la dejamos vacia(ya no jiji) para poder conectar a mysql en este caso seria heidi
    //aqui llamamos al metodo que abre MYSQL lo c reamos con static para llamarlo sin crear un objeto
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url,Usuario,Clave);
    }
}
