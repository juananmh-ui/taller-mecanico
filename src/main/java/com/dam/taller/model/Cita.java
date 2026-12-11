package com.dam.taller.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Getter
@Entity
@Table(name = "cita")
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = 100)
    private String motivo;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal importe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    protected Cita() {
    }

    public Cita(LocalDate fecha, String motivo, BigDecimal importe) {
        this.fecha = fecha;
        this.motivo = motivo;
        this.importe = importe;
    }

    void asignarCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void moverA(Cliente destino) {
        if (Objects.equals(cliente.getId(), destino.getId())) {
            return;
        }
        cliente.quitarCita(this);
        cliente = null;
        destino.agregarCita(this);
    }
}
