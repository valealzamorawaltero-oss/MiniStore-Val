package ministore.pruebas;   // Las pruebas viven aparte: NO van en el diagrama de clases.

import ministore.modelo.Categoria;
import ministore.repositorio.CategoriaRepositorio;

/**
 * Prueba de CategoriaRepositorio (versión MySQL). Se ejecuta con Shift + F6.
 * Comprueba el listado, la búsqueda por nombre y el guardado.
 *
 * IMPORTANTE: crea una categoría de prueba en MySQL.
 *
 * @author Mauricio
 */
public class PruebaCategoriaRepositorio {

    public static void main(String[] args) {

        CategoriaRepositorio categorias = new CategoriaRepositorio();   // Los datos están en MySQL.

        // 1. Listar las categorías configuradas en MySQL.
        for (Categoria c : categorias.listar()) {
            System.out.println(c.obtenerInformacion());
        }

        // 2. Buscar una que existe y una que no.
        System.out.println("¿Existe Lácteos? " + (categorias.buscarPorNombre("Lácteos") != null));   // true
        System.out.println("¿Existe Carnes? " + (categorias.buscarPorNombre("Carnes") != null));

        // 3. Guardar una nueva: MySQL asigna el id automáticamente.
        Categoria carnes = new Categoria(0, "Prueba " + System.currentTimeMillis());
        categorias.guardar(carnes);
        System.out.println("Id de categoría de prueba en MySQL: " + carnes.getId());
        System.out.println("Categorías: " + categorias.listar().size());
    }
}
