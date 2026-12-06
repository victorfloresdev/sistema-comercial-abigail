package com.comercialabigail.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase de utilidad y DataSource para gestionar la conexión JDBC
 * hacia la base de datos PostgreSQL de Comercial Abigail.
 */
public class ConexionBD {

    private static final String URL = "jdbc:postgresql://localhost:5432/bd_comercial_abigail";
    private static final String USER = "postgres";
    private static final String PASS = "admin123";

    // Carga explícita del driver PostgreSQL
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[ConexionBD] Error: Driver de PostgreSQL no encontrado.");
        }
    }

    /**
     * Obtiene una conexión activa hacia la base de datos PostgreSQL.
     * @return Connection objeto de conexión JDBC.
     * @throws SQLException si ocurre un error al conectar.
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /**
     * Cierra de manera segura una conexión JDBC activa.
     * @param cn Conexión a cerrar.
     */
    public static void cerrarConexion(Connection cn) {
        if (cn != null) {
            try {
                if (!cn.isClosed()) {
                    cn.close();
                }
            } catch (SQLException e) {
                System.err.println("[ConexionBD] Error al cerrar conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Verifica si es posible establecer conexión con PostgreSQL.
     * @return true si la conexión es exitosa, false en caso contrario.
     */
    public static boolean probarConexion() {
        try (Connection cn = obtenerConexion()) {
            return cn != null && !cn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
