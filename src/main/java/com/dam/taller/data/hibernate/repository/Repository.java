package com.dam.taller.data.hibernate.repository;

import org.hibernate.Session;

public interface Repository<T> {
    void guardar(Session sesion, T entidad);
}
