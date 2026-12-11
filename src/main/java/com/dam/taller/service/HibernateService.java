package com.dam.taller.service;

import com.dam.taller.data.hibernate.SessionFactoryProvider;
import com.dam.taller.data.hibernate.repository.CitaRepository;
import com.dam.taller.data.hibernate.repository.ClienteRepository;
import com.dam.taller.model.Cita;
import com.dam.taller.model.Cliente;
import org.hibernate.SessionFactory;

public class HibernateService {
    private final SessionFactory sessionFactory = SessionFactoryProvider.getSessionFactory();
    private final ClienteRepository clientes = new ClienteRepository();
    private final CitaRepository citas = new CitaRepository();

    public Cliente guardarClienteConCitas(Cliente cliente) {
        return sessionFactory.fromTransaction(sesion -> {
            clientes.guardar(sesion, cliente);
            for (Cita cita : cliente.getCitas()) {
                citas.guardar(sesion, cita);
            }
            return cliente;
        });
    }
}
