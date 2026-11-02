# Validación local realizada

Fecha: 2 de noviembre de 2026, America/Santiago.

- JDK Microsoft 21.0.12.1, compilación release 17.
- Spring Boot 4.1.1, Maven wrapper 3.9.16.
- `mvnw.cmd -o package`: BUILD SUCCESS; tres JAR ejecutables generados.
- 21 pruebas: BFF 5, Solicitudes 9, Catálogo 7; cero fallos y cero errores.
- `docker compose config --quiet`: correcto con credenciales ficticias.
- Sintaxis Python del configurador del broker: correcta.

Cobertura: autorización BFF (401/403/acceso cliente), propagación de errores, validación
de categoría local, compatibilidad por nombre, transición de estado inválida, guardado
antes de publicación, mensaje persistente, ACK/NACK/retorno/timeout, propagación de fallo
del consumidor y conversión JSON con escritura/reentrega en H2.

Los clientes HTTP y JwtDecoder del BFF están simulados: no se prueba Entra real ni llamadas
entre procesos. El JDK local presentó un error de conexión loopback al construir el cliente
HTTP durante la primera carga de contexto; las pruebas del BFF aíslan esas dependencias.
Las pruebas de mensajería simulan RabbitTemplate y no levantan un broker. H2 no equivale
a una instancia RDS MySQL. No se descargó ni ejecutó RabbitMQ ni se modificó AWS.

Por tanto esta validación NO acredita P1-P8 en infraestructura real. Ejecutar esas pruebas
con las instrucciones de EP2.md y completar EVIDENCIAS.md antes de la entrega.
