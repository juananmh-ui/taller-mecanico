package com.dam.taller.service;

import com.dam.taller.model.CitaRecord;
import com.dam.taller.model.ClienteRecord;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Collator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class FicherosService {
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public List<ClienteRecord> leerClientes(Path archivo) throws IOException {
        try (InputStream entrada = Files.newInputStream(archivo)) {
            List<ClienteRecord> clientes = mapper.readValue(entrada, new TypeReference<>() {});
            if (clientes == null || clientes.contains(null)) {
                throw new IOException("Se esperaba una lista JSON de clientes.");
            }
            return List.copyOf(clientes);
        }
    }

    public int generarAgenda(List<ClienteRecord> clientes, LocalDate fecha, Path destino) throws IOException {
        Collator ordenNombres = Collator.getInstance(Locale.forLanguageTag("es-ES"));
        List<ClienteRecord> ordenados = clientes.stream()
                .sorted(Comparator.comparing(ClienteRecord::nombre, ordenNombres))
                .toList();

        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL " + fecha);
        lineas.add("====================");
        int total = 0;
        for (ClienteRecord cliente : ordenados) {
            for (CitaRecord cita : cliente.citas()) {
                if (fecha.equals(cita.fecha())) {
                    lineas.add(cliente.nombre() + " - " + Objects.toString(cita.motivo(), "Sin motivo"));
                    total++;
                }
            }
        }
        if (total == 0) {
            lineas.add("No hay citas para esta fecha.");
        }
        lineas.add("");
        lineas.add("Total de citas: " + total);
        Files.write(destino, lineas);
        return total;
    }
}
