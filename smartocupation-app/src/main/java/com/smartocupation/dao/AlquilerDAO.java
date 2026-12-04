package com.smartocupation.dao;

import com.smartocupation.modelo.Alquiler;
import com.smartocupation.modelo.Cliente;
import com.smartocupation.modelo.Local;
import com.smartocupation.modelo.Vivienda;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Consultas sobre el histórico de alquileres. */
public class AlquilerDAO {

    // uno cada alquiler con su cliente, su vivienda y su local
    private static final String SQL_BASE =
            "SELECT a.num_expediente, a.fecha_entrada, a.meses_estimados, a.mensualidades_cobradas, "
          + "       a.mensualidades_pendientes, a.estado_cobro, "
          + "       c.id_cliente, c.nombre, c.apellidos, c.dni, c.telefono, c.email, "
          + "       c.direccion_facturacion, c.codigo_postal, c.metodo_pago, c.iban, "
          + "       v.id_vivienda, v.codigo_referencia, v.direccion, v.localidad, v.metros, "
          + "       v.habitaciones, v.banos, v.precio_mensual, "
          + "       l.id_local, l.nombre AS nombre_local, l.ciudad "
          + "FROM alquileres a "
          + "JOIN clientes c  ON a.id_cliente = c.id_cliente "
          + "JOIN viviendas v ON a.id_vivienda = v.id_vivienda "
          + "JOIN locales l   ON a.id_local = l.id_local "
          + "WHERE a.fecha_entrada BETWEEN ? AND ? ";

    /**
     * Busca los alquileres cuya fecha de entrada está entre desde y hasta (las dos incluidas).
     * Si idLocal o estado son null no se filtra por ellos.
     * Los ordeno de más reciente a más antiguo.
     */
    public List<Alquiler> buscar(LocalDate desde, LocalDate hasta, Integer idLocal, String estado) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_BASE);
        if (idLocal != null) {
            sql.append("AND a.id_local = ? ");
        }
        if (estado != null) {
            sql.append("AND a.estado_cobro = ? ");
        }
        sql.append("ORDER BY a.fecha_entrada DESC, a.num_expediente DESC");

        List<Alquiler> resultado = new ArrayList<>();
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int i = 1;
            ps.setDate(i++, Date.valueOf(desde));
            ps.setDate(i++, Date.valueOf(hasta));
            if (idLocal != null) {
                ps.setInt(i++, idLocal);
            }
            if (estado != null) {
                ps.setString(i, estado);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(crearAlquiler(rs));
                }
            }
        }
        return resultado;
    }

    /** Pasa una fila del ResultSet a un objeto Alquiler. */
    private Alquiler crearAlquiler(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"), rs.getString("apellidos"),
                rs.getString("dni"), rs.getString("telefono"), rs.getString("email"),
                rs.getString("direccion_facturacion"), rs.getString("codigo_postal"),
                rs.getString("metodo_pago"), rs.getString("iban"));

        Vivienda vivienda = new Vivienda(rs.getInt("id_vivienda"), rs.getString("codigo_referencia"),
                rs.getString("direccion"), rs.getString("localidad"), rs.getInt("metros"),
                rs.getInt("habitaciones"), rs.getInt("banos"), rs.getBigDecimal("precio_mensual"));

        Local local = new Local(rs.getInt("id_local"), rs.getString("nombre_local"), rs.getString("ciudad"));

        return new Alquiler(rs.getString("num_expediente"), rs.getDate("fecha_entrada").toLocalDate(),
                rs.getInt("meses_estimados"), cliente, vivienda, local,
                rs.getInt("mensualidades_cobradas"), rs.getInt("mensualidades_pendientes"),
                rs.getString("estado_cobro"));
    }
}
