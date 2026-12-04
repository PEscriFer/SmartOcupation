package com.smartocupation.informe;

import com.smartocupation.modelo.Alquiler;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Genera el informe de alquileres con JasperReports.
 *
 * El diseño está en resources/informes/alquileres.jrxml. Lo compilo la primera vez
 * que se usa y después lo relleno con los alquileres de la búsqueda (los mismos que
 * se ven en la tabla) mediante un JRBeanCollectionDataSource.
 */
public class GeneradorInforme {

    private static final String PLANTILLA = "/informes/alquileres.jrxml";

    // guardo el informe compilado para no compilarlo cada vez
    private static JasperReport informeCompilado;

    private static JasperReport getInforme() throws JRException {
        if (informeCompilado == null) {
            InputStream jrxml = GeneradorInforme.class.getResourceAsStream(PLANTILLA);
            if (jrxml == null) {
                throw new JRException("No se encuentra la plantilla " + PLANTILLA);
            }
            informeCompilado = JasperCompileManager.compileReport(jrxml);
        }
        return informeCompilado;
    }

    /**
     * Rellena el informe.
     * @param alquileres resultado de la búsqueda
     * @param rango      texto del rango de fechas usado
     * @param local      local elegido ("Todos los locales" si no se filtró)
     * @param estado     estado elegido ("Todos" si no se filtró)
     */
    public static JasperPrint generar(List<Alquiler> alquileres, String rango, String local, String estado) throws JRException {
        List<FilaInforme> filas = new ArrayList<>();
        for (Alquiler a : alquileres) {
            filas.add(new FilaInforme(a));
        }

        // parámetros del informe ($P{...} en el .jrxml)
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("RANGO", rango);
        parametros.put("LOCAL", local);
        parametros.put("ESTADO", estado);
        parametros.put("REPORT_LOCALE", Locale.forLanguageTag("es-ES")); // fechas y euros en formato español

        return JasperFillManager.fillReport(getInforme(), parametros, new JRBeanCollectionDataSource(filas));
    }

    /** Guarda el informe ya generado en un fichero PDF. */
    public static void exportarPdf(JasperPrint informe, String ruta) throws JRException {
        JasperExportManager.exportReportToPdfFile(informe, ruta);
    }
}
