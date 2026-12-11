package com.dam.taller.data.hibernate.repository;

import com.dam.taller.model.Cliente;
import org.hibernate.Session;

import java.util.Optional;

public class ClienteRepository implements Repository<Cliente> {
    @Override
    public void guardar(Session sesion, Cliente cliente) {
        sesion.persist(cliente);
    }

    public Optional<Cliente> buscarFichaCompleta(Session sesion, int id) {
        return sesion.createSelectionQuery("""
                select c from Cliente c
                left join fetch c.citas
                where c.id = :id
                """, Cliente.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }
}
