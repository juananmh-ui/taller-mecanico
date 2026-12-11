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
