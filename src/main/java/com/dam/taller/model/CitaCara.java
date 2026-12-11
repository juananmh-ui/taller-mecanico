package com.dam.taller.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CitaCara(LocalDate fecha, String motivo, BigDecimal importe,
                       String nombreCliente, String personaContacto) {
}
