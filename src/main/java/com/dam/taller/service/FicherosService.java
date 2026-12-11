package com.dam.taller.service;

import com.dam.taller.model.ClienteRecord;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
}
