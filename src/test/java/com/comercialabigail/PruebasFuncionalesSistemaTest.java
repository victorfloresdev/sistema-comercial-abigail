package com.comercialabigail;

import com.comercialabigail.dto.InventarioDTO;
import com.comercialabigail.interfaces.ClienteDAO;
import com.comercialabigail.interfaces.ComprobantePagoDAO;
import com.comercialabigail.interfaces.ProveedorDAO;
import com.comercialabigail.interfaces.VentaDAO;
import com.comercialabigail.modelo.ComprobantePago;
import com.comercialabigail.modelo.Venta;
import com.comercialabigail.servicio.StockService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Suite de 10 Pruebas Funcionales End-to-End del Sistema Comercial Abigail.
 * Cubre los 8 Casos de Uso (CU01-CU08), RF01-RF16 y RNF04, RNF05, RNF06, RNF08.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PruebasFuncionalesSistemaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProveedorDAO proveedorDAO;

    @Autowired
    private StockService stockService;

    @Autowired
    private ClienteDAO clienteDAO;

    @Autowired
    private VentaDAO ventaDAO;

    @Autowired
    private ComprobantePagoDAO comprobantePagoDAO;

    @Test
    @Order(1)
    @DisplayName("PF01: Autenticación válida y control de acceso por roles (CU01, RF01, RNF05)")
    void pf01AutenticacionYRoles() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "admin123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/menu"));

        // Un vendedor NO debe poder acceder a módulos exclusivos de Administrador
        mockMvc.perform(get("/proveedores").with(user("vendedor").roles("VENDEDOR")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/usuarios").with(user("vendedor").roles("VENDEDOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(2)
    @DisplayName("PF02: Rechazo de credenciales inválidas con alerta en rojo (CU01, RF01, RNF06)")
    void pf02RechazoCredencialesInvalidas() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "clave_incorrecta")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        mockMvc.perform(get("/login?error=true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Credenciales inválidas")))
                .andExpect(content().string(containsString("alert-danger-strict")));
    }

    @Test
    @Order(3)
    @DisplayName("PF03: Registro de proveedor y validación de RUC de 11 dígitos (CU02, RF15)")
    void pf03GestionProveedores() throws Exception {
        mockMvc.perform(post("/proveedores/guardar")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .with(csrf())
                        .param("rucProveedor", "20609988771")
                        .param("razonSocial", "Importadora Piura Toys S.A.C.")
                        .param("telefono", "999888777")
                        .param("procedencia", "Lima - Mesa Redonda"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMsg"));

        assertNotNull(proveedorDAO.read("20609988771"));

        // RUC inválido debe fallar
        mockMvc.perform(post("/proveedores/guardar")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .with(csrf())
                        .param("rucProveedor", "123")
                        .param("razonSocial", "Proveedor Inválido")
                        .param("telefono", "999")
                        .param("procedencia", "Lima"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMsg"));
    }

    @Test
    @Order(4)
    @DisplayName("PF04: Registro de mercadería con precios por volumen e imagen (CU03, RF02, RF03)")
    void pf04RegistrarMercaderia() throws Exception {
        mockMvc.perform(post("/productos/guardar")
                        .with(user("almacen").roles("ALMACEN"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-TEST1")
                        .param("rucProveedor", "20601234561")
                        .param("nombre", "Dron Juguete LED")
                        .param("categoria", "Electrónicos")
                        .param("costoBase", "30.00")
                        .param("precioMayor", "42.00")
                        .param("precioMenor", "55.00")
                        .param("imagenUrl", "/img/dron.jpg")
                        .param("stockInicial", "45")
                        .param("stockMinimo", "30")
                        .param("ubicacionAlmacen", "Estante D-1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMsg"));

        InventarioDTO inv = stockService.obtenerPorCodigoProducto("JUG-TEST1");
        assertNotNull(inv);
        assertEquals(45, inv.getCantidadActual());
    }

    @Test
    @Order(5)
    @DisplayName("PF05: Consulta de stock, ajuste auditado y alerta <= 30 (CU04, RF08, RF14, RF16)")
    void pf05ConsultarYAjustarStockConAlerta() throws Exception {
        // Vendedor no puede ajustar stock
        mockMvc.perform(post("/inventario/ajustar")
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-TEST1")
                        .param("nuevaCantidad", "15")
                        .param("motivo", "Intento no autorizado"))
                .andExpect(status().isForbidden());

        // Encargado de Almacén sí ajusta stock a 18 (activa alerta <= 30)
        mockMvc.perform(post("/inventario/ajustar")
                        .with(user("almacen").roles("ALMACEN"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-TEST1")
                        .param("nuevaCantidad", "18")
                        .param("motivo", "Conteo físico semanal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMsg"));

        InventarioDTO inv = stockService.obtenerPorCodigoProducto("JUG-TEST1");
        assertEquals(18, inv.getCantidadActual());
        assertTrue(inv.isStockBajo());
        assertEquals("Conteo físico semanal", inv.getMotivoUltimoAjuste());

        mockMvc.perform(get("/inventario").param("q", "JUG-TEST1").with(user("vendedor").roles("VENDEDOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Stock Bajo")));
    }

    @Test
    @Order(6)
    @DisplayName("PF06: Registro y búsqueda de clientes mayoristas de provincia (CU05, RF09)")
    void pf06GestionClientesMayoristas() throws Exception {
        mockMvc.perform(post("/clientes/guardar")
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("documentoIdentidad", "74112233")
                        .param("nombresCompletos", "Rosa María Ticliahuanca")
                        .param("tipoCliente", "MAYORISTA")
                        .param("telefono", "965443322")
                        .param("procedencia", "Ayabaca"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMsg"));

        assertNotNull(clienteDAO.read("74112233"));

        mockMvc.perform(get("/clientes").param("q", "Ayabaca").with(user("vendedor").roles("VENDEDOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rosa María Ticliahuanca")));
    }

    @Test
    @Order(7)
    @DisplayName("PF07: POS aplica tarifa minorista/mayorista automática y valida stock (CU06, RF04, RF05, RNF06)")
    void pf07PosTarifaPorVolumenYValidacionStock() throws Exception {
        MockHttpSession session = new MockHttpSession();

        // 5 unidades -> Tarifa MINORISTA (S/ 32.00)
        mockMvc.perform(post("/pos/agregar")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-001")
                        .param("cantidad", "5"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/pos").session(session).with(user("vendedor").roles("VENDEDOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MINORISTA")))
                .andExpect(content().string(containsString("160.00")));

        // Agregar 10 más -> Total 15 unidades (>= 12) -> Cambia a MAYORISTA (S/ 25.00 * 15 = 375.00)
        mockMvc.perform(post("/pos/agregar")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-001")
                        .param("cantidad", "10"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/pos").session(session).with(user("vendedor").roles("VENDEDOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MAYORISTA")))
                .andExpect(content().string(containsString("375.00")));

        // Solicitud por encima del stock disponible muestra error rojo
        mockMvc.perform(post("/pos/agregar")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-001")
                        .param("cantidad", "999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMsg"));
    }

    @Test
    @Order(8)
    @DisplayName("PF08: Ajuste «Bajar pedido» en POS recalcula en < 2s (CU06, RF06, RNF04)")
    void pf08BajarPedidoRendimientoMenor2Segundos() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/pos/agregar")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-001")
                        .param("cantidad", "15"))
                .andExpect(status().is3xxRedirection());

        long inicioNs = System.nanoTime();
        MvcResult result = mockMvc.perform(post("/pos/api/ajustar")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-001")
                        .param("nuevaCantidad", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montoTotal").value(192.0))
                .andExpect(jsonPath("$.items[0].tipoTarifaAplicada").value("MINORISTA"))
                .andReturn();
        long elapsedMs = (System.nanoTime() - inicioNs) / 1_000_000;

        assertTrue(elapsedMs < 2000, "El recálculo debe ser menor a 2000 ms, tomó: " + elapsedMs + " ms");
        assertNotNull(result.getResponse().getContentAsString());
    }

    @Test
    @Order(9)
    @DisplayName("PF09: Confirmación de pedido, cobro Yape, descuento de stock y ticket 80mm (CU07, RF07, RF10, RF11)")
    void pf09CobroYDescuentoAutomaticoStock() throws Exception {
        MockHttpSession session = new MockHttpSession();
        int stockAntes = stockService.obtenerPorCodigoProducto("JUG-001").getCantidadActual();

        mockMvc.perform(post("/pos/cliente")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("documentoCliente", "74112233"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/pos/agregar")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf())
                        .param("codigoProducto", "JUG-001")
                        .param("cantidad", "12"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/pos/confirmar")
                        .session(session)
                        .with(user("vendedor").roles("VENDEDOR"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMsg"));

        List<Venta> pendientes = ventaDAO.listarPendientesCobro();
        assertFalse(pendientes.isEmpty());
        Integer codigoVenta = pendientes.get(0).getCodigoVenta();

        mockMvc.perform(post("/caja/cobrar")
                        .with(user("cajero").roles("CAJERO"))
                        .with(csrf())
                        .param("codigoVenta", String.valueOf(codigoVenta))
                        .param("metodoPago", "YAPE")
                        .param("tipoDocumento", "BOLETA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/caja/ticket/" + codigoVenta));

        int stockDespues = stockService.obtenerPorCodigoProducto("JUG-001").getCantidadActual();
        assertEquals(stockAntes - 12, stockDespues);

        ComprobantePago comp = comprobantePagoDAO.buscarPorCodigoVenta(codigoVenta);
        assertNotNull(comp);
        assertEquals("80MM", comp.getFormatoImpresion());

        mockMvc.perform(get("/caja/ticket/" + codigoVenta).with(user("cajero").roles("CAJERO")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("COMERCIAL ABIGAIL")))
                .andExpect(content().string(containsString("YAPE")));
    }

    @Test
    @Order(10)
    @DisplayName("PF10: Cierre de caja diario, ranking de alta rotación y exportación CSV (CU08, RF12, RF13, RNF08)")
    void pf10ReportesCierreYExportacion() throws Exception {
        String hoy = LocalDate.now().toString();

        mockMvc.perform(post("/reportes/cierre")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .with(csrf())
                        .param("fechaInicio", hoy)
                        .param("fechaFin", hoy))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("300.00")))
                .andExpect(content().string(containsString("Muñeca Interactiva Navidad")));

        mockMvc.perform(get("/reportes/exportar")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .param("inicio", hoy)
                        .param("fin", hoy))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(containsString("REPORTE CIERRE DE CAJA")));
    }
}
