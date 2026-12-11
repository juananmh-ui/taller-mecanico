# Taller mecánico

- El proyecto utiliza Maven y el paquete base `com.dam.taller`.
- `Main` ejecuta las operaciones de ficheros, JDBC e Hibernate en orden.
- `model` contiene los records usados por el JSON y las entidades `Cliente` y `Cita`.
- `service` contiene `FicherosService`, `JdbcService` y `HibernateService`. `data` contiene las conexiones y los repositorios.
- `clientes.json` proporciona los datos de entrada. `schema.sql` define las tablas `cliente` y `cita`.
- JDBC y Hibernate trabajan con la misma base de datos mediante conexiones y transacciones propias.
- Mantén la relación bidireccional entre clientes y citas, y comprueba las operaciones afectadas cuando cambie el código.
- Trabaja dentro de este proyecto. Antes de usar Git, comprueba la raíz con `git rev-parse --show-toplevel` y prepara únicamente los archivos del cambio.
