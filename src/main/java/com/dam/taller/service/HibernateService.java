package com.dam.taller.service;

import com.dam.taller.data.hibernate.SessionFactoryProvider;
import com.dam.taller.data.hibernate.repository.CitaRepository;
import com.dam.taller.data.hibernate.repository.ClienteRepository;
import com.dam.taller.model.Cita;
import com.dam.taller.model.CitaCara;
import com.dam.taller.model.Cliente;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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

    public Optional<Cliente> buscarFichaCompleta(int clienteId) {
        return sessionFactory.fromTransaction(sesion -> clientes.buscarFichaCompleta(sesion, clienteId));
    }

    public boolean moverCita(int citaId, int clienteDestinoId) {
        return sessionFactory.fromTransaction(sesion -> {
            Cita cita = citas.buscarPorId(sesion, citaId).orElse(null);
            Cliente destino = clientes.buscarPorId(sesion, clienteDestinoId).orElse(null);
            if (cita == null || destino == null) {
                return false;
            }
            cita.moverA(destino);
            return true;
        });
    }

    public List<CitaCara> citasCaras(BigDecimal minimo) {
        return sessionFactory.fromTransaction(sesion -> citas.citasCaras(sesion, minimo));
    }
}
