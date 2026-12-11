# Examen práctico

- Crea y modifica archivos solo dentro de este proyecto. Consulta el enunciado y los apuntes que indique el usuario como referencia de solo lectura.
- Antes de editar o preparar commits, ejecuta `git rev-parse --show-toplevel` desde el proyecto. El resultado debe ser la carpeta que contiene este archivo. Si Git devuelve otra ruta, detén las operaciones de Git y avisa al usuario.
- Ejecuta los comandos de Git con `git -C` y la ruta verificada del proyecto. Prepara para cada commit únicamente los archivos concretos de ese cambio.
- Empieza por el esquema de arquitectura y ajusta la implementación a los requisitos del enunciado y a los apuntes de clase.

## Taller mecánico

- Proyecto Maven Java 21 de Juan Antonio Moreno Hevilla. El paquete base es `com.dam.taller`.
- Mantén `Main` como punto de prueba. En cada historia incorpora su prueba y ejecuta el recorrido anterior antes de preparar el commit.
- Usa `model` para los records del JSON y las entidades, `service` para los tres servicios y `data` para las conexiones y repositorios cuando correspondan.
- Conserva los nombres de métodos de las historias y la estructura de datos de los anexos. Mantén separados el acceso a ficheros, las operaciones JDBC y las operaciones Hibernate.
