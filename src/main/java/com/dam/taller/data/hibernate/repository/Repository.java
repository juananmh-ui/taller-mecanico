package com.dam.taller.data.hibernate.repository;

import org.hibernate.Session;

import java.util.Optional;

public interface Repository<T> {
    void guardar(Session sesion, T entidad);
    Optional<T> buscarPorId(Session sesion, int id);
}
