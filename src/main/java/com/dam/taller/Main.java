package com.dam.taller;

import com.dam.taller.data.hibernate.SessionFactoryProvider;
import com.dam.taller.data.jdbc.ConnectionFactory;
import com.dam.taller.model.Cita;
import com.dam.taller.model.CitaCara;
import com.dam.taller.model.CitaRecord;
import com.dam.taller.model.Cliente;
import com.dam.taller.model.ClienteRecord;
import com.dam.taller.service.FicherosService;
import com.dam.taller.service.HibernateService;
import com.dam.taller.service.JdbcService;
import org.hibernate.HibernateException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger REGISTRO_HIBERNATE = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        Path archivo = args.length == 0 ? Path.of("clientes.json") : Path.of(args[0]);
        if (args.length == 0 && Files.notExists(archivo)) {
            archivo = Path.of("ejemplos", "clientes-ejemplo.json");
        }
        FicherosService ficheros = new FicherosService();
        System.out.println("H1 leerClientes");
        System.out.println("Fichero de clientes: " + archivo);

        try {
            List<ClienteRecord> clientes = ficheros.leerClientes(archivo);
            mostrarClientes(clientes);

            LocalDate fecha = LocalDate.parse(args.length < 2 ? "2025-03-05" : args[1]);
            Path agenda = Path.of("agenda-" + fecha + ".txt");
            System.out.printf("%nH2 generarAgenda%n");
            int citas = ficheros.generarAgenda(clientes, fecha, agenda);
            System.out.printf("Agenda generada: %s | Total de citas: %d%n", agenda, citas);

            System.out.printf("%nH3 importarMascotas (clientes del taller)%n");
            JdbcService jdbc = new JdbcService(new ConnectionFactory());
            int primeraImportacion = jdbc.importarMascotas(clientes);
            int segundaImportacion = jdbc.importarMascotas(clientes);
            System.out.printf("Primera importación: %d clientes insertados%n", primeraImportacion);
            System.out.printf("Segunda importación: %d clientes insertados%n", segundaImportacion);

            System.out.printf("%nH4 registrarCita%n");
            Integer idClienteImportado = null;
            if (clientes.isEmpty()) {
                System.out.println("La prueba necesita un cliente del JSON.");
            } else {
                ClienteRecord cliente = clientes.getFirst();
                idClienteImportado = jdbc.buscarIdCliente(cliente);
                CitaRecord nuevaCita = new CitaRecord(fecha, "Cambio de aceite", new BigDecimal("45.00"));
                jdbc.registrarCita(idClienteImportado, nuevaCita);
                System.out.printf("Cliente %d (%s) | Cita registrada | Última cita: %s%n",
                        idClienteImportado, cliente.nombre(), fecha);
            }

            System.out.printf("%nH5 facturacionPorCliente%n");
            jdbc.facturacionPorCliente().forEach((id, total) ->
                    System.out.printf("Cliente %d | Total: %s EUR%n", id, total));

            probarHibernate(fecha, idClienteImportado);
        } catch (NoSuchFileException error) {
            System.err.println("No se encuentra el fichero de clientes: " + archivo.toAbsolutePath());
            System.exit(1);
        } catch (IOException error) {
            System.err.println("Error al trabajar con los ficheros: " + error.getMessage());
            System.exit(1);
        } catch (DateTimeParseException error) {
            System.err.println("Fecha de agenda inválida. Usa el formato AAAA-MM-DD.");
            System.exit(1);
        } catch (SQLException error) {
            System.err.println("Error de MySQL: " + error.getMessage());
            System.exit(1);
        } catch (HibernateException error) {
            System.err.println("Error de Hibernate: " + error.getMessage());
            System.exit(1);
        }
    }

    private static void probarHibernate(LocalDate fecha, Integer idClienteImportado) {
        REGISTRO_HIBERNATE.setLevel(Level.SEVERE);
        try {
            System.out.printf("%nH6 guardarClienteConCitas%n");
            HibernateService servicio = new HibernateService();
            Cliente cliente = new Cliente("Talleres Vega", "Empresa", fecha, "Sara Vega", "600000003");
            Cita citaTrasladada = new Cita(fecha, "Cambio de neumáticos", new BigDecimal("120.00"));
            cliente.agregarCita(citaTrasladada);
            cliente.agregarCita(new Cita(fecha.plusDays(1), "Revisión general", new BigDecimal("80.00")));
            Cliente guardado = servicio.guardarClienteConCitas(cliente);
            System.out.printf("Cliente %d (%s) guardado con %d citas%n",
                    guardado.getId(), guardado.getNombre(), guardado.getCitas().size());

            System.out.printf("%nH7 buscarFichaCompleta%n");
            servicio.buscarFichaCompleta(guardado.getId()).ifPresentOrElse(
                    Main::mostrarFicha,
                    () -> System.out.println("Cliente no encontrado."));

            System.out.printf("%nH8 moverCita%n");
            if (idClienteImportado == null) {
                System.out.println("La prueba necesita un cliente del JSON como destino.");
            } else {
                boolean movida = servicio.moverCita(citaTrasladada.getId(), idClienteImportado);
                System.out.printf("Cita %d | Origen: %d | Destino: %d | %s%n",
                        citaTrasladada.getId(), guardado.getId(), idClienteImportado,
                        movida ? "Traslado correcto" : "Sin cambios");
                servicio.buscarFichaCompleta(guardado.getId()).ifPresent(Main::mostrarFicha);
                servicio.buscarFichaCompleta(idClienteImportado).ifPresent(Main::mostrarFicha);
            }

            BigDecimal minimo = new BigDecimal("45.00");
            System.out.printf("%nH9 citasCaras | Importe superior a %s EUR%n", minimo);
            System.out.println("Fecha | Motivo | Importe | Cliente | Contacto");
            for (CitaCara cita : servicio.citasCaras(minimo)) {
                System.out.printf("%s | %s | %s EUR | %s | %s%n",
                        cita.fecha(), cita.motivo(), cita.importe(), cita.nombreCliente(), cita.personaContacto());
            }
        } finally {
            SessionFactoryProvider.cerrar();
        }
    }

    private static void mostrarFicha(Cliente cliente) {
        System.out.printf("Ficha %d | %s | %s | Alta: %s%n",
                cliente.getId(), cliente.getNombre(), cliente.getTipo(), cliente.getFechaAlta());
        System.out.printf("Contacto: %s | Teléfono: %s | Última cita: %s%n",
                cliente.getPersonaContacto(), cliente.getTelefonoContacto(), cliente.getUltimaCita());
        System.out.printf("Citas de la ficha: %d%n", cliente.getCitas().size());
        for (Cita cita : cliente.getCitas()) {
            System.out.printf("  Cita %d | %s | %s | %s EUR%n",
                    cita.getId(), cita.getFecha(), cita.getMotivo(), cita.getImporte());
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
