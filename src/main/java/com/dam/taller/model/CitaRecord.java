package com.dam.taller.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CitaRecord(LocalDate fecha, String motivo, BigDecimal importe) {
}
