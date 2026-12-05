package ministore.pruebas;   // Las pruebas viven aparte: NO van en el diagrama de clases.

import ministore.controlador.ClienteControlador;
import ministore.modelo.Cliente;
import ministore.repositorio.ClienteRepositorio;

/**
 * Prueba de ClienteControlador con MySQL, SIN ventana. Se ejecuta con Shift + F6.
 * IMPORTANTE: crea y desactiva un cliente de prueba en MySQL.
 *
 * @author Mauricio
 */
public class PruebaClienteControlador {

    public static void main(String[] args) {

        ClienteRepositorio clientes = new ClienteRepositorio();
        ClienteControlador controlador = new ClienteControlador(clientes);

        // 1. Validaciones de guardar.
        System.out.println(controlador.guardarCliente("", "Laura Díaz", "", ""));          // documento vacío
        System.out.println(controlador.guardarCliente("12345678", "Laura Díaz", "", "")); // documento ya sembrado

        // 2. Guardar con datos correctos.
        String documento = "T" + System.currentTimeMillis();
        System.out.println(controlador.guardarCliente(documento, "Laura Díaz", "3001112233", ""));

        // 3. Buscar el cliente recién creado.
        Cliente laura = controlador.buscarCliente(documento);
        System.out.println("Buscar cliente de prueba: " + (laura != null ? laura.getNombre() : "no encontrado"));

        // 4. Actualizar el registro creado.
        System.out.println(controlador.actualizarCliente(laura.getId(), documento,
                "Laura Díaz actualizada", "3159998877", "laura@correo.com"));

        // 5. El cliente genérico sembrado está protegido; el registro de prueba se desactiva.
        Cliente general = clientes.buscarPorDocumento("0000000");
        System.out.println(controlador.desactivarCliente(general.getId()));
        System.out.println(controlador.desactivarCliente(laura.getId()));
        System.out.println(controlador.desactivarCliente(-1));
    }
}
