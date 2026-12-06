package com.comercialabigail.interfaces;

/**
 * Interfaz genérica para el Patrón DAO (Data Access Object).
 * Define las operaciones CRUD estándar desacoplando la lógica de negocio
 * de la implementación concreta de persistencia (Hibernate / PostgreSQL).
 *
 * @param <E> Tipo de entidad o DTO gestionado.
 * @param <K> Tipo de la clave primaria.
 */
public interface DataAccessObject<E, K> {

    void create(E entity);

    E read(K id);

    void update(E entity);

    void delete(K id);
}
