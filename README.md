# Taller mecánico

Juan Antonio Moreno Hevilla

Proyecto Maven de Java 21 para gestionar los clientes y las citas de un taller mecánico.

## Arquitectura

- `Main` será el punto de entrada para probar las historias en orden.
- `model` contiene los records de entrada y alojará las entidades `Cliente` y `Cita`.
- `service` reúne los servicios de ficheros, JDBC e Hibernate descritos en el esquema.
- `data.jdbc` y `data.hibernate` son los paquetes previstos para los accesos independientes a MySQL.
- `Cliente` y `Cita` tendrán una relación bidireccional de uno a muchos mediante `cita.cliente_id`.

El diseño inicial está en [Taller_Arquitectura_C1.pdf](documentacion/Taller_Arquitectura_C1.pdf).

## H1 · Leer clientes

`FicherosService.leerClientes(Path)` carga en memoria los clientes y sus citas con Jackson. El módulo `JavaTimeModule` interpreta las fechas ISO como `LocalDate`. Los importes se representan mediante `BigDecimal`.

1. Abre `pom.xml` como proyecto Maven en IntelliJ y usa un JDK 21 o posterior.
2. Pon `clientes.json` del Anexo B en la raíz y ejecuta `com.dam.taller.Main` desde IntelliJ. Usa la raíz del proyecto como directorio de trabajo.
3. Para repetir la prueba con los datos de ejemplo, pon `ejemplos/clientes-ejemplo.json` en los argumentos de programa de la configuración de `Main`. Run mostrará dos clientes, uno con una cita y otro sin citas.

El proyecto incluye un fichero de prueba basado en el formato del Anexo B. H1 trabaja con el fichero y mantiene el resultado en memoria.

## H2 · Generar agenda

`FicherosService.generarAgenda` guarda en UTF-8 las citas del día indicado, ordenadas por nombre de cliente. Cada línea contiene el nombre y el motivo. Si no hay citas, el fichero lo indica y muestra un total de cero.

Usa `ejemplos/clientes-ejemplo.json 2025-03-05` como argumentos de `Main`. El programa genera `agenda-2025-03-05.txt` en el directorio de trabajo. El segundo argumento indica la fecha y, si falta, se usa `2025-03-05`, la del ejemplo del enunciado.

## Conexión JDBC

Ejecuta `schema.sql` en MySQL una vez al preparar `taller_clientes`. El script incluye las definiciones de `cliente` y `cita` del Anexo A.

En **Run → Edit Configurations → Environment variables** de IntelliJ, configura `TALLER_DB_USER` y `TALLER_DB_PASSWORD` con tus credenciales locales. Por defecto se usa `root` con contraseña vacía y `jdbc:mysql://127.0.0.1:3306/taller_clientes`. Si tu conexión utiliza otro puerto o servidor, establece `TALLER_DB_URL`.

## H3 · Importar clientes

`JdbcService.importarClientes` recibe la lista de H1 e inserta los clientes que todavía no existen. Usa el nombre y la persona de contacto para detectar duplicados. Las consultas son parametrizadas y el lote se guarda dentro de una transacción.

En una base de prueba vacía, `Main` inserta los dos clientes del ejemplo en la primera llamada y muestra cero en la segunda. La importación de H3 escribe en la tabla `cliente`. Las citas del JSON se usan para la agenda de H2.
