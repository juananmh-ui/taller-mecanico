package com.dam.taller.model;

import java.time.LocalDate;
import java.util.List;

public record ClienteRecord(String nombre, String tipo, LocalDate fechaAlta,
                            String personaContacto, String telefonoContacto,
                            List<CitaRecord> citas) {
    public ClienteRecord {
        citas = citas == null ? List.of() : List.copyOf(citas);
    }
}
