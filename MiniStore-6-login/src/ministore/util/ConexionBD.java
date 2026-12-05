/*
 * =========================================================================
 *  CLASE: ConexionBD                      PAQUETE: ministore.util
 * =========================================================================
 *
 *  ¿PARA QUÉ SIRVE?
 *    Abre la conexión entre el programa Java y la base de datos MySQL.
 *    Lee la configuración local de conexión desde variables de entorno,
 *    para no guardar credenciales de una máquina en el código fuente.
 *
 *  ¿CON QUIÉN SE CONECTA?
 *    Usa:      DriverManager y Connection (de java.sql) y, por dentro,
 *              el conector mysql-connector-j (el .jar de Libraries).
 *    La usan:  los repositorios de MySQL (a partir de la sesión 12).
 *
 *  ¿QUÉ DEBE EXISTIR ANTES DE CREAR ESTA CLASE?
 *    - MySQL Server instalado y en ejecución (servicio MySQL80).
 *    - La base de datos ministore, creada con Minitienda.sql.
 *    - El .jar de Connector/J agregado a Libraries.
 * =========================================================================
 */
package ministore.util;

import java.sql.Connection;      // Representa una conexión abierta con la base de datos.
import java.sql.DriverManager;   // El "conmutador" que abre conexiones usando el conector.
import java.sql.SQLException;    // El error que lanza Java cuando algo falla con la base de datos.

/**
 * Abre conexiones con la base de datos ministore.
 *
 * @author Mauricio
 */
public class ConexionBD {

    // =====================================================================
    // CONFIGURACIÓN DE CONEXIÓN
    // static final: pertenecen a la clase y NO cambian mientras el programa
    // se ejecuta. Por convención, las constantes se escriben en MAYÚSCULAS.
    // =====================================================================

    // Defaults para MySQL local. Cada desarrollador puede sobrescribirlos sin
    // editar ni guardar credenciales en el repositorio.
    private static final String URL = valorConfigurado(
            "MINISTORE_DB_URL",
            "jdbc:mysql://localhost:3306/ministore?serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8");
    private static final String USUARIO = valorConfigurado("MINISTORE_DB_USER", "root");
    private static final String CLAVE = valorConfigurado("MINISTORE_DB_PASSWORD", "");

    // =====================================================================
    // CONSTRUCTOR PRIVADO
    // Nadie necesita crear objetos ConexionBD: se usa directamente
    // ConexionBD.obtenerConexion(), igual que Seguridad.hashSHA256().
    // =====================================================================
    private ConexionBD() {
    }

    private static String valorConfigurado(String nombre, String valorPredeterminado) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isEmpty() ? valorPredeterminado : valor;
    }

    // =====================================================================
    // obtenerConexion: abre y devuelve una conexión NUEVA.
    // static: se llama con el nombre de la clase, sin hacer new.
    // throws SQLException: si el servidor está apagado, la contraseña es
    // incorrecta o la base de datos no existe, Java lanza un SQLException.
    // Este método no lo atrapa: lo deja pasar ("throws") para que quien
    // lo llame decida qué mensaje mostrar.
    // =====================================================================
    public static Connection obtenerConexion() throws SQLException {
        try {
            // Carga el driver para dar un error claro si falta Connector/J.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró Connector/J. Verifique que el JAR de lib/ esté "
                    + "incluido en el proyecto y vuelva a compilar.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
