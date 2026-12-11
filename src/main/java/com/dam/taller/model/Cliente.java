package com.dam.taller.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "cliente")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(name = "fecha_alta")
    private LocalDate fechaAlta;

    @Column(name = "persona_contacto", nullable = false, length = 80)
    private String personaContacto;

    @Column(name = "telefono_contacto", length = 20)
    private String telefonoContacto;

    @Column(name = "ultima_cita")
    private LocalDate ultimaCita;

    @OneToMany(mappedBy = "cliente")
    private List<Cita> citas = new ArrayList<>();

    protected Cliente() {
    }

    public Cliente(String nombre, String tipo, LocalDate fechaAlta, String personaContacto, String telefonoContacto) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.fechaAlta = fechaAlta;
        this.personaContacto = personaContacto;
        this.telefonoContacto = telefonoContacto;
    }

    public void agregarCita(Cita cita) {
        if (cita.getCliente() != null) {
            throw new IllegalArgumentException("La cita ya pertenece a un cliente.");
        }
        citas.add(cita);
        cita.asignarCliente(this);
    }

    public List<Cita> getCitas() {
        return List.copyOf(citas);
    }

    void quitarCita(Cita cita) {
        citas.remove(cita);
    }
}
