# Taller mecánico

Juan Antonio Moreno Hevilla

Proyecto Maven de Java 21 para gestionar los clientes y las citas de un taller mecánico. `Main` demuestra H1 a H9 en orden.

## Arquitectura

- `Main` es el punto de entrada para probar las historias en orden.
- `model` contiene los records y las entidades `Cliente` y `Cita`.
- `service` reúne `FicherosService`, `JdbcService` y `HibernateService`.
- `data.jdbc` abre conexiones JDBC. `data.hibernate` contiene el proveedor de sesiones y los repositorios.
- `Cliente` y `Cita` tienen una relación bidireccional de uno a muchos mediante `cita.cliente_id`.

El diseño inicial está en [Taller_Arquitectura_C1.pdf](documentacion/Taller_Arquitectura_C1.pdf).

## H1 · Leer clientes

`FicherosService.leerClientes(Path)` carga en memoria los clientes y sus citas con Jackson. El módulo `JavaTimeModule` interpreta las fechas ISO como `LocalDate`. Los importes se representan mediante `BigDecimal`.

1. Abre `pom.xml` como proyecto Maven en IntelliJ y usa un JDK 21 o posterior.
2. Ejecuta `com.dam.taller.Main` desde IntelliJ con la raíz del proyecto como directorio de trabajo. Si está `clientes.json` del Anexo B en la raíz, `Main` lo usa. Si falta, carga `ejemplos/clientes-ejemplo.json`.
3. Para repetir la prueba con los datos de ejemplo, selecciona **Taller - Main (ejemplo)** en el desplegable de IntelliJ y pulsa **Run**. La primera historia muestra dos clientes, uno con una cita y otro sin citas.

El proyecto incluye un fichero de prueba basado en el Anexo B. El primer cliente reproduce el elemento que aparece en la hoja y el segundo permite probar una lista de citas vacía. El enunciado también menciona un `clientes.json` entregado con el examen. Si se dispone de ese archivo, debe colocarse en la raíz y ejecutarse `Main` sin argumentos para trabajar con sus datos. H1 lee el JSON y mantiene el resultado en memoria.

## H2 · Generar agenda

`FicherosService.generarAgenda` guarda en UTF-8 las citas del día indicado, ordenadas por nombre de cliente. Cada línea contiene el nombre y el motivo. Si no hay citas, el fichero lo indica y muestra un total de cero.

Usa `ejemplos/clientes-ejemplo.json 2025-03-05` como argumentos de `Main`. El programa genera `agenda-2025-03-05.txt` en el directorio de trabajo. El segundo argumento indica la fecha y, si falta, se usa `2025-03-05`, la del ejemplo del enunciado.

## Conexión JDBC

Ejecuta `schema.sql` en MySQL una vez al preparar `taller_clientes`. El script incluye las definiciones de `cliente` y `cita` del Anexo A.

El archivo `schema.sql` contiene las instrucciones de creación. La base queda creada en el servidor MySQL después de ejecutar ese script. Los datos se incorporan mediante las historias de usuario al ejecutar `Main`.

En **Run → Edit Configurations**, selecciona **Taller - Main (ejemplo)** y añade `TALLER_DB_USER` y `TALLER_DB_PASSWORD` en **Environment variables** con tus credenciales locales. Por defecto se usa `root` con contraseña vacía y `jdbc:mysql://127.0.0.1:3306/taller_clientes`. Si tu conexión utiliza otro puerto o servidor, establece `TALLER_DB_URL`.

## H3 · Importar clientes

`JdbcService.importarMascotas` recibe la lista de clientes de H1 e inserta los que todavía no existen. El nombre del método sigue la foto de la historia H3, que usa «importarMascotas» para la importación de clientes. `importarClientes` conserva el nombre que figura en el esquema y llama al mismo método. Se usan el nombre y la persona de contacto para detectar duplicados. Las consultas son parametrizadas y el lote se guarda dentro de una transacción.

En una base de prueba vacía, `Main` inserta los dos clientes del ejemplo en la primera llamada y muestra cero en la segunda. La importación de H3 escribe en la tabla `cliente`. Las citas del JSON se usan para la agenda de H2.

## H4 a H9 · Citas y consultas

H4 y H5 se implementan en `src/main/java/com/dam/taller/service/JdbcService.java`. Sus pruebas se ejecutan desde `Main` después de H3.

| Historia | Qué comprueba `Main` |
| --- | --- |
| H4 `registrarCita` | Inserta una cita y actualiza `ultima_cita` en la misma transacción JDBC. |
| H5 `facturacionPorCliente` | Consulta la suma de citas por ID de cliente. Los clientes sin citas aparecen con total cero. |
| H6 `guardarClienteConCitas` | Guarda con Hibernate a Talleres Vega y sus dos citas en una transacción. |
| H7 `buscarFichaCompleta` | Recupera al cliente con sus citas mediante `LEFT JOIN FETCH`. |
| H8 `moverCita` | Mueve la cita de 120,00 EUR a Transportes Lara y vuelve a mostrar ambas fichas. |
| H9 `citasCaras` | Con un mínimo de 45,00 EUR, imprime 120,00 y 80,00 EUR, con su cliente y persona de contacto. |

Hibernate lee `src/main/resources/hibernate.cfg.xml` y valida el esquema de MySQL. Usa las mismas variables `TALLER_DB_*` que JDBC para apuntar a la misma base, con su propia sesión y transacción.

Cada ejecución de la demostración crea citas y un cliente de prueba. Para ver los mismos totales y los ID del ejemplo, parte de una base de demostración vacía.

## Demostración

- [Vídeo de H1 a H9 en IntelliJ IDEA](documentacion/Taller_IntelliJ_H1_H9.mp4)
- [Capturas del panel Run para las nueve historias](documentacion/capturas-intellij)
- [Guía de arquitectura, pruebas y defensa](documentacion/Taller_Hasta_H9.pdf)
