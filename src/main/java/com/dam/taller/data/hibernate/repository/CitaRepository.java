package com.dam.taller.data.hibernate.repository;

import com.dam.taller.model.Cita;
import org.hibernate.Session;

public class CitaRepository implements Repository<Cita> {
    @Override
    public void guardar(Session sesion, Cita cita) {
        sesion.persist(cita);
    }
}
