package com.smartocupation.servicio;

import com.smartocupation.dao.AlquilerDAO;
import com.smartocupation.modelo.Alquiler;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * Proceso de búsqueda de alquileres: comprueba los filtros que llegan de la interfaz
 * y hace la consulta con el DAO. Es la parte que he probado con JUnit.
 */
public class BuscadorAlquileres {

    private final AlquilerDAO dao;

    public BuscadorAlquileres() {
        this(new AlquilerDAO());
    }

    public BuscadorAlquileres(AlquilerDAO dao) {
        this.dao = dao;
    }

    /**
     * Busca con fechas LocalDate.
     * @throws IllegalArgumentException si falta una fecha o el inicio es posterior al fin
     */
    public List<Alquiler> buscar(LocalDate desde, LocalDate hasta, Integer idLocal, String estado) throws SQLException {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Hay que indicar la fecha de inicio y la de fin");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }
        // "Todos" en el desplegable de estado llega como null o vacío
        if (estado != null && estado.isBlank()) {
            estado = null;
        }
        return dao.buscar(desde, hasta, idLocal, estado);
    }

    /** Igual que el anterior pero con las fechas java.util.Date que devuelve el JDateChooser. */
    public List<Alquiler> buscar(Date desde, Date hasta, Integer idLocal, String estado) throws SQLException {
        return buscar(aLocalDate(desde), aLocalDate(hasta), idLocal, estado);
    }

    private static LocalDate aLocalDate(Date fecha) {
        return fecha == null ? null : fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
