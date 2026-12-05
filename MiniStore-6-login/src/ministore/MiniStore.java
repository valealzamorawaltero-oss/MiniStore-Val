/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package ministore;

import ministore.modelo.Categoria;
import ministore.modelo.Producto;
import ministore.modelo.Cliente;
import ministore.modelo.DetalleVenta;
import ministore.modelo.Usuario;
import ministore.modelo.Rol;
import ministore.util.Seguridad;
import ministore.modelo.Tienda;
import ministore.modelo.Venta;
/**
 *
 * @author Mauricio
 */
public class MiniStore {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // El programa arranca aquí: Aplicacion crea los repositorios y abre el login.
        java.awt.EventQueue.invokeLater(() -> new Aplicacion().iniciar());
    }

}
