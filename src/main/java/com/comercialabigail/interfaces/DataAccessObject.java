package com.comercialabigail.interfaces;

import java.sql.SQLException;

/**
 * Interfaz genérica para el Patrón DAO (Data Access Object).
 * Define las operaciones CRUD estándar desacoplando la lógica de negocio
 * del motor de persistencia.
 *
 * @param <E> Tipo de entidad o DTO gestionado.
 * @param <K> Tipo del identificador o clave primaria.
 */
public interface DataAccessObject<E, K> {

    /**
     * Registra una nueva entidad en la base de datos (CREATE).
     * @param entity Objeto DTO a persistir.
     * @throws SQLException si ocurre un error de acceso a datos.
     */
    void create(E entity) throws SQLException;

    /**
     * Consulta una entidad por su clave primaria (READ).
     * @param id Identificador único de la entidad.
     * @return Objeto DTO encontrado o null si no existe.
     * @throws SQLException si ocurre un error de acceso a datos.
     */
    E read(K id) throws SQLException;

    /**
     * Actualiza los datos de una entidad existente (UPDATE).
     * @param entity Objeto DTO con los datos modificados.
     * @throws SQLException si ocurre un error de acceso a datos.
     */
    void update(E entity) throws SQLException;

    /**
     * Elimina una entidad por su identificador (DELETE).
     * @param id Identificador único de la entidad a eliminar.
     * @throws SQLException si ocurre un error de acceso a datos.
     */
    void delete(K id) throws SQLException;
}
