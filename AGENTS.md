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

## Evaluación y entrega

- La arquitectura en papel cuenta un 30 % y se entrega al profesor antes de programar. Los requisitos funcionales cuentan un 30 %, las buenas prácticas, simplicidad y coherencia con clase un 20 %, y la organización del proyecto y del repositorio un 20 %.
- La IA está permitida. La defensa individual puede incluir explicar o modificar el código después de la entrega. El factor de autoría (×1, ×0,5 o ×0,25) se aplica a funcionalidad, buenas prácticas y repositorio. El peso del diseño en papel se calcula aparte.
- Después de cada historia, registra qué hace, qué resultado demuestra su funcionamiento y en qué método se puede hacer un cambio. Prioriza soluciones sencillas que sigan los apuntes y los ejemplos de clase.
- La Parte 2 se entrega con la URL del repositorio público de GitHub y un vídeo que muestre la aplicación funcionando. Mantén los commits por historia y las instrucciones de ejecución en el README.
