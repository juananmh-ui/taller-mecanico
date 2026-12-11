package com.dam.taller.data.hibernate.repository;

import com.dam.taller.model.Cita;
import com.dam.taller.model.CitaCara;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.util.List;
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

    public List<CitaCara> citasCaras(Session sesion, BigDecimal minimo) {
        return sesion.createSelectionQuery("""
                select new com.dam.taller.model.CitaCara(c.fecha, c.motivo, c.importe,
                                                         cl.nombre, cl.personaContacto)
                from Cita c join c.cliente cl
                where c.importe > :minimo
                order by c.importe desc, c.id
                """, CitaCara.class)
                .setParameter("minimo", minimo)
                .getResultList();
    }
}
