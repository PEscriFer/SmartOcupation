# SmartOcupation - Consulta de alquileres

Trabajo de enfoque del módulo **Desarrollo de Interfaces** (2º DAM).

Aplicación de escritorio en Java Swing para que los empleados de los locales de SmartOcupation consulten el histórico de alquileres, vean el estado de los cobros y generen un informe.

## Qué incluye

- **Ventana única** con filtros, tabla de resultados y pestañas con los datos del alquiler, del cliente y de la vivienda. Los avisos se muestran con diálogos.
- **Componente propio `SelectorRangoFechas`** (módulo `selector-rango-fechas`), hecho a partir de `com.toedter.calendar.JDateChooser`. Se empaqueta como `selector-rango-fechas-1.0.jar` y la aplicación lo usa como dependencia.
- **Base de datos MySQL** con locales, viviendas, clientes y alquileres (`sql/smartocupation.sql`). Todos los datos son inventados.
- **Informe con JasperReports** (`resources/informes/alquileres.jrxml`) de los alquileres encontrados, con los filtros aplicados y el resumen de cobros. Se ve dentro de la aplicación con el visor `JRViewer` y se puede imprimir o guardar en PDF.
- **Pruebas JUnit 5** del proceso de búsqueda de alquileres.

## Cómo ejecutarlo

1. Arrancar MySQL en XAMPP y ejecutar `sql/smartocupation.sql` en phpMyAdmin.
2. Abrir la carpeta del proyecto en IntelliJ (el `pom.xml` de la raíz) y dejar que Maven descargue las librerías.
3. Ejecutar `com.smartocupation.Main` (módulo `smartocupation-app`).
4. Para las pruebas: con MySQL arrancado, ejecutar `BuscadorAlquileresTest` o `mvn test`.

Si MySQL tiene contraseña, se cambia en `dao/Conexion.java`.

## Estructura

```
selector-rango-fechas/      componente propio (JavaBean) basado en JDateChooser
smartocupation-app/
  modelo/                   Local, Cliente, Vivienda, Alquiler
  dao/                      conexión y consultas JDBC
  servicio/                 BuscadorAlquileres (validación + búsqueda)
  vista/                    ventana principal, tabla, detalle y diálogo del informe
  informe/                  rellena el informe de JasperReports
  resources/informes/       plantilla alquileres.jrxml
  src/test/                 pruebas JUnit de la búsqueda
sql/smartocupation.sql      creación de la base de datos y datos de ejemplo
```
