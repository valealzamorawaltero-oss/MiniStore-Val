package ministore.pruebas;   // Las pruebas viven aparte: NO van en el diagrama de clases.

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import ministore.controlador.LoginControlador;
import ministore.modelo.Usuario;
import ministore.repositorio.CategoriaRepositorio;
import ministore.repositorio.ClienteRepositorio;
import ministore.repositorio.ProductoRepositorio;
import ministore.repositorio.UsuarioRepositorio;
import ministore.util.ConexionBD;

/**
 * Prueba de ConexionBD. Se ejecuta con Shift + F6.
 * Comprueba la conexión, las consultas principales y las cuentas demo.
 * Si esta prueba falla, nada de lo que sigue va a funcionar.
 *
 * @author Mauricio
 */
public class PruebaConexion {

    public static void main(String[] args) {

        // try-with-resources: lo que se abre dentro de los paréntesis del try
        // (la conexión, la instrucción y el resultado) se CIERRA SOLO al
        // terminar, aunque ocurra un error. Así no quedan conexiones abiertas.
        try (Connection conexion = ConexionBD.obtenerConexion();
             Statement instruccion = conexion.createStatement();
             ResultSet resultado = instruccion.executeQuery(
                     "SELECT COUNT(*) AS total FROM productos WHERE activo = TRUE")) {

            if (!resultado.next()) {
                throw new SQLException("La consulta de prueba no devolvió resultados.");
            }

            int productosActivos = resultado.getInt("total");
            int categorias = new CategoriaRepositorio().listar().size();
            int clientes = new ClienteRepositorio().listar().size();
            int productos = new ProductoRepositorio().listar().size();
            if (productos != productosActivos) {
                throw new SQLException("La consulta del repositorio no coincide con los productos activos.");
            }
            LoginControlador login = new LoginControlador(new UsuarioRepositorio());
            Usuario administrador = new UsuarioRepositorio().buscarPorNombreUsuario("admin");
            if (administrador == null || !administrador.verificarContrasena("admin123")
                    || !login.iniciarSesion("admin", "admin123").startsWith("Bienvenido")) {
                throw new SQLException("La cuenta de demostración admin no coincide con la contraseña esperada.");
            }

            System.out.println("¡Conexión exitosa!");
            System.out.println("Base de datos: " + conexion.getCatalog());
            System.out.println("Productos activos: " + productosActivos + " (DAO: " + productos + ")");
            System.out.println("Categorías: " + categorias + "; clientes activos: " + clientes);
            System.out.println("Login de administrador: correcto");

        } catch (SQLException e) {
            System.err.println("No se pudo conectar o validar la base de datos.");
            System.err.println("Motivo: " + e.getMessage());
            System.exit(1);
        }
    }
}
