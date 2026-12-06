package com.comercialabigail;

import com.comercialabigail.controlador.ProductoController;
import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.modelo.Producto;
import com.comercialabigail.util.ConexionBD;

/**
 * Clase principal de arranque del prototipo para el Avance de Proyecto Final 3 (APF3).
 * Demuestra la integración de la Arquitectura por Capas, el Patrón MVC y el Patrón DAO
 * conectado a la base de datos PostgreSQL de Comercial Abigail.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("  SISTEMA WEB DE GESTIÓN DE INVENTARIO Y VENTAS - COMERCIAL ABIGAIL            ");
        System.out.println("  MÓDULO DE PRUEBA APF3: ARQUITECTURA EN CAPAS, PATRÓN MVC Y PATRÓN DAO         ");
        System.out.println("================================================================================");

        // 1. Verificación de conectividad con PostgreSQL
        System.out.println("\n[PASO 1] Comprobando conexión JDBC con PostgreSQL (bd_comercial_abigail)...");
        boolean conexionExitosa = ConexionBD.probarConexion();

        if (conexionExitosa) {
            System.out.println("[ÉXITO] Conexión establecida correctamente con PostgreSQL en localhost:5432.");
            ejecutarDemostracionCompleta();
        } else {
            System.out.println("[AVISO] No se pudo conectar al servidor local PostgreSQL.");
            System.out.println("        Asegúrese de tener el servicio PostgreSQL 16 activo y la base de datos");
            System.out.println("        'bd_comercial_abigail' creada con el script SQL de la entrega.");
            System.out.println("\n[DEMO EN MEMORIA] Ejecutando simulación de reglas de negocio MVC...");
            ejecutarDemostracionEnMemoria();
        }

        System.out.println("\n================================================================================");
        System.out.println("  FIN DE EJECUCIÓN DEL PROTOTIPO APF3 - EQUIPO CODE & LOGIC                     ");
        System.out.println("================================================================================");
    }

    /**
     * Ejecuta el flujo completo MVC + DAO sobre PostgreSQL.
     */
    private static void ejecutarDemostracionCompleta() {
        ProductoController controller = new ProductoController();

        // Limpieza previa del ítem de prueba para permitir re-ejecuciones continuas
        try {
            controller.eliminarProducto("JUG-APF3");
        } catch (Exception ignored) {
        }

        System.out.println("\n[PASO 2] Listando catálogo actual desde la base de datos (DAO findAll)...");
        controller.listarCatalogo();

        System.out.println("\n[PASO 3] Registrando producto de prueba (DAO create)...");
        ProductoDTO nuevo = new ProductoDTO(
                "JUG-APF3",
                "20601234561",
                "Pista de Carreras Luminosa 360",
                "Juguetes",
                28.00,
                48.00,
                38.00,
                "/img/pista360.jpg"
        );
        controller.registrarProducto(nuevo);

        System.out.println("\n[PASO 4] Consulta y cotización de venta minorista (< 12 unidades - MVC)...");
        controller.consultarYCotizar("JUG-APF3", 5);

        System.out.println("\n[PASO 5] Consulta y cotización de venta mayorista (>= 12 unidades - MVC)...");
        controller.consultarYCotizar("JUG-APF3", 24);

        System.out.println("\n[PASO 6] Listado actualizado de productos en catálogo...");
        controller.listarCatalogo();
    }

    /**
     * Demostración en memoria de la regla de precios por volumen (RF05)
     * en caso de no disponer de la BD levantada en tiempo de ejecución.
     */
    private static void ejecutarDemostracionEnMemoria() {
        Producto producto = new Producto(
                "JUG-001",
                "20601234561",
                "Muñeca Interactiva Navidad",
                "Muñecas",
                20.00,
                32.00,
                25.00,
                "/img/muneca.jpg"
        );

        int cantMinorista = 4;
        int cantMayorista = 15;

        System.out.println("Producto: " + producto.getNombre());
        System.out.println("Precio menor (unitario): S/ " + producto.getPrecioMenor());
        System.out.println("Precio mayor (docena+):  S/ " + producto.getPrecioMayor());
        System.out.println("-------------------------------------------------------");
        System.out.println("Cotización 1 (" + cantMinorista + " unidades): S/ "
                + producto.obtenerPrecioPorVolumen(cantMinorista) + " c/u | Subtotal: S/ "
                + producto.calcularSubtotal(cantMinorista) + " [Minorista]");
        System.out.println("Cotización 2 (" + cantMayorista + " unidades): S/ "
                + producto.obtenerPrecioPorVolumen(cantMayorista) + " c/u | Subtotal: S/ "
                + producto.calcularSubtotal(cantMayorista) + " [Mayorista]");
    }
}
