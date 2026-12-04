package com.smartocupation.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre la conexión con la base de datos de MySQL (XAMPP). */
public class Conexion {

    // uso el usuario root de XAMPP, que viene sin contraseña
    private static final String URL = "jdbc:mysql://localhost:3306/smartocupation";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
