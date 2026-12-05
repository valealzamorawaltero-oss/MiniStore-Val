package ministore.pruebas;   // Las pruebas viven aparte: NO van en el diagrama de clases.

import ministore.controlador.LoginControlador;
import ministore.repositorio.UsuarioRepositorio;

/**
 * Prueba de LoginControlador con MySQL, SIN ventana. Se ejecuta con Shift + F6.
 * Solo CONSULTA: no cambia los datos.
 *
 * @author Mauricio
 */
public class PruebaLoginControlador {

    public static void main(String[] args) {

        UsuarioRepositorio usuarios = new UsuarioRepositorio();
        LoginControlador login = new LoginControlador(usuarios);

        // 1. Datos vacíos.
        System.out.println(login.iniciarSesion("", "admin123"));
        System.out.println(login.iniciarSesion("vendedor", ""));

        // 2. Usuario que no existe y contraseña equivocada: el MISMO mensaje.
        System.out.println(login.iniciarSesion("pedro", "pedro123"));
        System.out.println(login.iniciarSesion("vendedor", "Vendedor123"));

        // 3. (Minitienda.sql no trae usuarios desactivados; para probarlo,
        //    ponga activo = FALSE a 'vendedor' en la tabla usuarios.)

        // 4. Datos correctos: un vendedor y un administrador.
        System.out.println(login.iniciarSesion("vendedor", "admin123"));
        System.out.println("¿Es administrador? " + login.getUsuarioActual().esAdministrador());   // false
        System.out.println(login.iniciarSesion("admin", "admin123"));
        System.out.println("¿Es administrador? " + login.getUsuarioActual().esAdministrador());   // true

        // 5. Cerrar sesión.
        login.cerrarSesion();
        System.out.println("¿Alguien entró? " + (login.getUsuarioActual() != null));     // false
    }
}
