package ministore.pruebas;   // Las pruebas viven aparte: NO van en el diagrama de clases.

import ministore.modelo.Usuario;
import ministore.repositorio.UsuarioRepositorio;

/**
 * Prueba de UsuarioRepositorio (versión MySQL). Se ejecuta con Shift + F6.
 * Solo consulta los datos creados por Minitienda.sql.
 *
 * @author Mauricio
 */
public class PruebaUsuarioRepositorio {

    public static void main(String[] args) {

        UsuarioRepositorio usuarios = new UsuarioRepositorio();

        // 1. Listar: los 2 usuarios activos de Minitienda.sql (admin y vendedor).
        System.out.println("--- Prueba 1: listar ---");
        for (Usuario u : usuarios.listar()) {
            System.out.println(u.getId() + ". " + u.getNombreUsuario() + " - " + u.obtenerInformacion());
        }

        // 2. Buscar por nombre de usuario: el que existe y uno que no existe.
        System.out.println("--- Prueba 2: buscar por nombre de usuario ---");
        Usuario vendedor = usuarios.buscarPorNombreUsuario("vendedor");
        System.out.println("vendedor: " + (vendedor != null ? vendedor.obtenerInformacion() : "no existe"));
        System.out.println("pedro: " + usuarios.buscarPorNombreUsuario("pedro"));                       // null

        // 3. La contraseña: el hash de MySQL y el de Java deben coincidir.
        System.out.println("--- Prueba 3: verificar la contraseña ---");
        System.out.println("admin123: " + vendedor.verificarContrasena("admin123"));   // true
        System.out.println("Admin123: " + vendedor.verificarContrasena("Admin123"));   // false

        // 4. El rol llega con el JOIN.
        System.out.println("--- Prueba 4: el rol ---");
        Usuario admin = usuarios.buscarPorNombreUsuario("admin");
        System.out.println(admin.getNombreUsuario() + " es administrador: " + admin.esAdministrador());   // true
        System.out.println("vendedor es administrador: " + vendedor.esAdministrador());                        // false
    }
}
