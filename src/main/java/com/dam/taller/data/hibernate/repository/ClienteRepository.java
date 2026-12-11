package com.dam.taller.data.hibernate.repository;

import com.dam.taller.model.Cliente;
import org.hibernate.Session;

public class ClienteRepository implements Repository<Cliente> {
    @Override
    public void guardar(Session sesion, Cliente cliente) {
        sesion.persist(cliente);
    }
}
