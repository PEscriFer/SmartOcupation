package com.smartocupation.servicio;

import com.smartocupation.modelo.Alquiler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del proceso de búsqueda de alquileres.
 * Las lanzo contra la base de datos smartocupation con los datos del script
 * sql/smartocupation.sql, así que MySQL tiene que estar arrancado.
 */
class BuscadorAlquileresTest {

    private final BuscadorAlquileres buscador = new BuscadorAlquileres();

    private static LocalDate fecha(String texto) {
        return LocalDate.parse(texto);
    }

    @Test
    @DisplayName("Un rango que cubre todo el histórico devuelve los 30 alquileres")
    void rangoCompletoDevuelveTodos() throws SQLException {
        List<Alquiler> lista = buscador.buscar(fecha("2025-01-01"), fecha("2026-12-31"), null, null);
        assertEquals(30, lista.size());
    }

    @Test
    @DisplayName("Solo se devuelven los alquileres con fecha de entrada dentro del rango")
    void filtraPorFechaDeEntrada() throws SQLException {
        LocalDate desde = fecha("2026-01-01");
        LocalDate hasta = fecha("2026-12-31");
        List<Alquiler> lista = buscador.buscar(desde, hasta, null, null);

        assertEquals(16, lista.size());
        for (Alquiler a : lista) {
            assertFalse(a.getFechaEntrada().isBefore(desde), a.getNumExpediente() + " es anterior al rango");
            assertFalse(a.getFechaEntrada().isAfter(hasta), a.getNumExpediente() + " es posterior al rango");
        }
    }

    @Test
    @DisplayName("Las fechas de inicio y fin están incluidas en la búsqueda")
    void limitesDelRangoIncluidos() throws SQLException {
        // EXP-2025-0008 entra el 07/06/2025 y EXP-2025-0010 el 11/08/2025
        List<Alquiler> lista = buscador.buscar(fecha("2025-06-07"), fecha("2025-08-11"), null, null);
        assertEquals(3, lista.size());

        List<Alquiler> unDia = buscador.buscar(fecha("2025-06-07"), fecha("2025-06-07"), null, null);
        assertEquals(1, unDia.size());
        assertEquals("EXP-2025-0008", unDia.get(0).getNumExpediente());
    }

    @Test
    @DisplayName("Los resultados salen del más reciente al más antiguo")
    void ordenDescendente() throws SQLException {
        List<Alquiler> lista = buscador.buscar(fecha("2026-01-01"), fecha("2026-12-31"), null, null);
        assertEquals("EXP-2026-0030", lista.get(0).getNumExpediente());
        assertEquals("EXP-2026-0015", lista.get(lista.size() - 1).getNumExpediente());
        for (int i = 1; i < lista.size(); i++) {
            assertFalse(lista.get(i).getFechaEntrada().isAfter(lista.get(i - 1).getFechaEntrada()));
        }
    }

    @Test
    @DisplayName("Un rango sin alquileres devuelve una lista vacía (no null)")
    void rangoSinResultados() throws SQLException {
        List<Alquiler> lista = buscador.buscar(fecha("2020-01-01"), fecha("2020-12-31"), null, null);
        assertNotNull(lista);
        assertTrue(lista.isEmpty());
    }

    @Test
    @DisplayName("Filtro por local")
    void filtroPorLocal() throws SQLException {
        List<Alquiler> lista = buscador.buscar(fecha("2025-01-01"), fecha("2026-12-31"), 2, null);
        assertEquals(12, lista.size());
        assertTrue(lista.stream().allMatch(a -> a.getLocal().getId() == 2));
    }

    @Test
    @DisplayName("Filtro por estado de cobro")
    void filtroPorEstado() throws SQLException {
        List<Alquiler> lista = buscador.buscar(fecha("2025-01-01"), fecha("2026-12-31"), null, "Impagado");
        assertEquals(7, lista.size());
        assertTrue(lista.stream().allMatch(a -> a.getEstadoCobro().equals("Impagado")));
    }

    @Test
    @DisplayName("Filtros combinados: local, estado y rango a la vez")
    void filtrosCombinados() throws SQLException {
        List<Alquiler> lista = buscador.buscar(fecha("2026-01-01"), fecha("2026-12-31"), 3, "Impagado");
        assertEquals(2, lista.size());
        assertEquals("EXP-2026-0022", lista.get(0).getNumExpediente());
        assertEquals("EXP-2026-0016", lista.get(1).getNumExpediente());
    }

    @Test
    @DisplayName("Un estado en blanco se trata como \"Todos\"")
    void estadoEnBlancoNoFiltra() throws SQLException {
        List<Alquiler> lista = buscador.buscar(fecha("2025-01-01"), fecha("2026-12-31"), null, "  ");
        assertEquals(30, lista.size());
    }

    @Test
    @DisplayName("El alquiler trae los datos del cliente y de la vivienda")
    void datosCompletosDelAlquiler() throws SQLException {
        Alquiler a = buscador.buscar(fecha("2025-06-07"), fecha("2025-06-07"), null, null).get(0);

        assertEquals(6, a.getMesesEstimados());
        assertEquals("Finalizado", a.getEstadoCobro());
        assertEquals("Javier Morales Blanco", a.getCliente().getNombreCompleto());
        assertEquals("76787065R", a.getCliente().getDni());
        assertEquals("SO-MLG-002", a.getVivienda().getCodigoReferencia());
        assertEquals(0, new BigDecimal("1180.00").compareTo(a.getVivienda().getPrecioMensual()));
        assertEquals(0, new BigDecimal("7080.00").compareTo(a.getImporteCobrado()));
    }

    @Test
    @DisplayName("Si la fecha de inicio es posterior a la de fin se lanza IllegalArgumentException")
    void rangoInvertidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> buscador.buscar(fecha("2026-12-31"), fecha("2026-01-01"), null, null));
    }

    @Test
    @DisplayName("Si falta alguna fecha se lanza IllegalArgumentException")
    void fechaNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> buscador.buscar((LocalDate) null, fecha("2026-12-31"), null, null));
        assertThrows(IllegalArgumentException.class,
                () -> buscador.buscar(fecha("2025-01-01"), (LocalDate) null, null, null));
    }
}
