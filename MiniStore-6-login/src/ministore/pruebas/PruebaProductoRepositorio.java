package ministore.pruebas;   // Las pruebas viven aparte: NO van en el diagrama de clases.

import ministore.modelo.Producto;
import ministore.repositorio.CategoriaRepositorio;
import ministore.repositorio.ProductoRepositorio;

/**
 * Prueba de ProductoRepositorio (versión MySQL). Se ejecuta con Shift + F6.
 *
 * IMPORTANTE: crea y desactiva un producto de prueba en MySQL.
 *
 * @author Mauricio
 */
public class PruebaProductoRepositorio {

    public static void main(String[] args) {

        CategoriaRepositorio categorias = new CategoriaRepositorio();
        ProductoRepositorio productos = new ProductoRepositorio(categorias);

        // 1. Listar los productos activos.
        for (Producto p : productos.listar()) {
            System.out.println(p.getId() + ". " + p.obtenerInformacion());
        }

        // 2. Buscar por código, sin importar mayúsculas.
        System.out.println("¿Existe P001? " + (productos.buscarPorCodigo("P001") != null));   // true
        System.out.println("¿Existe p002? " + (productos.buscarPorCodigo("p002") != null));   // true
        System.out.println("¿Existe P099? " + (productos.buscarPorCodigo("P099") != null));   // false

        // 3. Buscar por nombre (RF6).
        System.out.println("Con 'ar': " + productos.buscarPorNombre("ar").size() + " productos");

        // 4. La categoría llega con el JOIN.
        //    En MySQL se compara por id: cada consulta crea objetos NUEVOS.
        Producto cocaCola = productos.buscarPorCodigo("P001");
        System.out.println("Categoría de P001: " + cocaCola.getCategoria().getNombre());
        System.out.println("¿Misma categoría? "
                + (cocaCola.getCategoria().getId() == categorias.buscarPorNombre("Bebidas").getId()));

        // 5. Crear, actualizar y desactivar un registro de prueba.
        String codigoPrueba = "T" + System.currentTimeMillis();
        Producto prueba = new Producto(codigoPrueba, "Producto integración",
                cocaCola.getCategoria(), 100, 150, 3);
        productos.guardar(prueba);
        Producto leido = productos.buscarPorCodigo(codigoPrueba);
        leido.setDescripcion("Actualizado");
        productos.actualizar(leido);
        productos.desactivar(leido.getId());
        System.out.println("¿El producto de prueba se conservó desactivado? "
                + !productos.buscarPorId(leido.getId()).isActivo());
    }
}
