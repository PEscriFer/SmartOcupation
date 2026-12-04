package com.smartocupation.dao;

import com.smartocupation.modelo.Local;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Consulta de los locales para rellenar el desplegable. */
public class LocalDAO {

    public List<Local> listar() throws SQLException {
        List<Local> locales = new ArrayList<>();
        String sql = "SELECT id_local, nombre, ciudad FROM locales ORDER BY nombre";
        try (Connection con = Conexion.abrir();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                locales.add(new Local(rs.getInt("id_local"), rs.getString("nombre"), rs.getString("ciudad")));
            }
        }
        return locales;
    }
}
