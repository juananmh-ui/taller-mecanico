package com.dam.taller;

import com.dam.taller.model.CitaRecord;
import com.dam.taller.model.ClienteRecord;
import com.dam.taller.service.FicherosService;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Path archivo = args.length == 0 ? Path.of("clientes.json") : Path.of(args[0]);
        FicherosService ficheros = new FicherosService();
        System.out.println("H1 leerClientes");

        try {
            List<ClienteRecord> clientes = ficheros.leerClientes(archivo);
            mostrarClientes(clientes);

            LocalDate fecha = LocalDate.parse(args.length < 2 ? "2025-03-05" : args[1]);
            Path agenda = Path.of("agenda-" + fecha + ".txt");
            System.out.printf("%nH2 generarAgenda%n");
            int citas = ficheros.generarAgenda(clientes, fecha, agenda);
            System.out.printf("Agenda generada: %s | Total de citas: %d%n", agenda, citas);
        } catch (IOException error) {
            System.err.println("Error al trabajar con los ficheros: " + error.getMessage());
            System.exit(1);
        } catch (DateTimeParseException error) {
            System.err.println("Fecha de agenda inválida. Usa el formato AAAA-MM-DD.");
            System.exit(1);
        }
    }

    private static void mostrarClientes(List<ClienteRecord> clientes) {
        System.out.printf("Clientes cargados: %d%n", clientes.size());
        for (ClienteRecord cliente : clientes) {
            System.out.printf("%n%s | %s | Alta: %s%n", cliente.nombre(), cliente.tipo(), cliente.fechaAlta());
            System.out.printf("Contacto: %s | Teléfono: %s%n", cliente.personaContacto(), cliente.telefonoContacto());
            System.out.printf("Citas cargadas: %d%n", cliente.citas().size());
            for (CitaRecord cita : cliente.citas()) {
                System.out.printf("  %s | %s | %s EUR%n", cita.fecha(), cita.motivo(), cita.importe());
            }
        }
    }
}
