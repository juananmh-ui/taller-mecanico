package com.dam.taller;

import com.dam.taller.model.CitaRecord;
import com.dam.taller.model.ClienteRecord;
import com.dam.taller.service.FicherosService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Path archivo = args.length == 0 ? Path.of("clientes.json") : Path.of(args[0]);
        FicherosService ficheros = new FicherosService();
        System.out.println("H1 leerClientes");

        try {
            List<ClienteRecord> clientes = ficheros.leerClientes(archivo);
            System.out.printf("Clientes cargados: %d%n", clientes.size());
            for (ClienteRecord cliente : clientes) {
                System.out.printf("%n%s | %s | Alta: %s%n", cliente.nombre(), cliente.tipo(), cliente.fechaAlta());
                System.out.printf("Contacto: %s | Teléfono: %s%n", cliente.personaContacto(), cliente.telefonoContacto());
                System.out.printf("Citas cargadas: %d%n", cliente.citas().size());
                for (CitaRecord cita : cliente.citas()) {
                    System.out.printf("  %s | %s | %s EUR%n", cita.fecha(), cita.motivo(), cita.importe());
                }
            }
        } catch (IOException error) {
            System.err.printf("No se pudo leer %s. %s%n", archivo, error.getMessage());
            System.exit(1);
        }
    }
}
