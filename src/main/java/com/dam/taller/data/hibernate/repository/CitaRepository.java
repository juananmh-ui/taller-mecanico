package com.dam.taller.data.hibernate.repository;

import com.dam.taller.model.Cita;
import org.hibernate.Session;

import java.util.Optional;

public class CitaRepository implements Repository<Cita> {
    @Override
    public void guardar(Session sesion, Cita cita) {
        sesion.persist(cita);
    }

    @Override
    public Optional<Cita> buscarPorId(Session sesion, int id) {
        return Optional.ofNullable(sesion.find(Cita.class, id));
    }
}
