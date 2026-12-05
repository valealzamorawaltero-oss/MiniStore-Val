package ministore.pruebas;

import ministore.controlador.LoginControlador;
import ministore.modelo.Categoria;
import ministore.modelo.Cliente;
import ministore.modelo.Producto;
import ministore.repositorio.CategoriaRepositorio;
import ministore.repositorio.ClienteRepositorio;
import ministore.repositorio.ProductoRepositorio;
import ministore.repositorio.UsuarioRepositorio;

/**
 * Prueba de integración de la conexión, el login y los repositorios MySQL.
 * Ejecutar solo en una base local de desarrollo; deja desactivados los datos
 * de prueba que crea.
 */
public class PruebaIntegracionRepositorio {

    public static void main(String[] args) {
        probarLogin();
        probarProductos();
        probarClientes();
        System.out.println("Pruebas de integración completadas.");
    }

    private static void probarLogin() {
        LoginControlador login = new LoginControlador(new UsuarioRepositorio());

        verificar(login.iniciarSesion("admin", "admin123").startsWith("Bienvenido"),
                "La cuenta de demostración admin no pudo iniciar sesión.");
        verificar(login.getUsuarioActual() != null && login.getUsuarioActual().esAdministrador(),
                "El rol administrador no se cargó correctamente.");
        verificar(login.iniciarSesion("vendedor", "admin123").startsWith("Bienvenido"),
                "La cuenta de demostración vendedor no pudo iniciar sesión.");
        verificar(!login.getUsuarioActual().esAdministrador(),
                "El vendedor fue cargado con permisos de administrador.");
        verificar(!login.iniciarSesion("admin", "incorrecta").startsWith("Bienvenido")
                        && login.getUsuarioActual() == null,
                "El login aceptó una contraseña incorrecta.");
    }

    private static void probarProductos() {
        CategoriaRepositorio categorias = new CategoriaRepositorio();
        ProductoRepositorio productos = new ProductoRepositorio(categorias);
        verificar(!categorias.listar().isEmpty(), "No hay categorías en la base de datos.");

        String codigo = "T" + System.currentTimeMillis();
        Categoria categoria = categorias.listar().get(0);
        Producto nuevo = new Producto(codigo, "Producto integración", categoria, 100, 150, 3);
        nuevo.setDescripcion("Prueba CRUD");
        productos.guardar(nuevo);
        verificar(nuevo.getId() > 0, "MySQL no devolvió el id del producto.");

        Producto leido = productos.buscarPorCodigo(codigo);
        verificar(leido != null && leido.getCategoria().getId() == categoria.getId(),
                "No se pudo consultar el producto y su categoría.");
        leido.setDescripcion("Producto actualizado");
        leido.setPrecioVenta(175);
        verificar(productos.actualizar(leido), "No se pudo actualizar el producto.");
        verificar("Producto actualizado".equals(productos.buscarPorId(leido.getId()).getDescripcion()),
                "El cambio del producto no quedó guardado.");
        verificar(productos.desactivar(leido.getId()), "No se pudo desactivar el producto.");
        verificar(!productos.buscarPorId(leido.getId()).isActivo(),
                "El producto desactivado no se conservó en la base de datos.");
    }

    private static void probarClientes() {
        ClienteRepositorio clientes = new ClienteRepositorio();
        String documento = "T" + System.currentTimeMillis();
        Cliente nuevo = new Cliente(documento, "Cliente integración", "3000000000",
                "integracion@example.invalid");
        nuevo.setDireccion("Dirección de prueba");
        clientes.guardar(nuevo);
        verificar(nuevo.getId() > 0, "MySQL no devolvió el id del cliente.");

        Cliente leido = clientes.buscarPorDocumento(documento);
        verificar(leido != null && "Dirección de prueba".equals(leido.getDireccion()),
                "No se pudo consultar la dirección del cliente.");
        leido.setDireccion("Dirección actualizada");
        leido.setTelefono("3111111111");
        verificar(clientes.actualizar(leido), "No se pudo actualizar el cliente.");
        Cliente actualizado = clientes.buscarPorId(leido.getId());
        verificar("Dirección actualizada".equals(actualizado.getDireccion())
                        && "3111111111".equals(actualizado.getTelefono()),
                "Los cambios del cliente no quedaron guardados.");
        verificar(clientes.desactivar(leido.getId()), "No se pudo desactivar el cliente.");
        verificar(!clientes.buscarPorId(leido.getId()).isActivo(),
                "El cliente desactivado no se conservó en la base de datos.");
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
