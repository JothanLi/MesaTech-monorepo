# Publicación del laboratorio MesaTech EP3

## Cuentas de RabbitMQ

En el broker i-0b33074e6c12bc95a, crear el administrador local `mesatech_admin`
para la administración del contenedor y dos cuentas de aplicación sin rol
administrativo. Se generan contraseñas aleatorias, almacenadas fuera del
repositorio y sin mostrarlas en capturas o salidas.

| Cuenta | Vhost | Configurar | Escribir | Leer |
|---|---|---|---|---|
| catalogo_pub | mesatech | Ninguno | catalogo.exchange | Ninguno |
| solicitudes_cons | mesatech | Ninguno | Ninguno | solicitudes.catalogo.queue |

Crear exchange direct durable `catalogo.exchange`, cola durable
`solicitudes.catalogo.queue` y binding `categoria.creada`. El puerto de gestión
15672 continúa bloqueado por el SG para Internet; se administra desde localhost.

## API Gateway con integración privada

Crear una HTTP API `mesatech-ep3` en us-east-1 con rutas protegidas
`ANY /v1/{proxy+}` y `ANY /v2/{proxy+}` y stage `$default` con despliegue automático.
Autorizador JWT de Microsoft Entra ID:

- Issuer: https://login.microsoftonline.com/79581a2c-2540-462e-b342-1e3bc0921737/v2.0
- Audience: a8e89fa3-198a-4799-94c9-1ed15f32f248
- Fuente: cabecera Authorization.
- CORS: http://localhost:3000; cabeceras Authorization y Content-Type.

La API acepta tráfico HTTPS público; las operaciones de negocio exigen JWT y el
BFF vuelve a validarlo y aplicar los roles. No se habilita acceso público al
puerto del BFF. Las rutas `OPTIONS /v1/{proxy+}` y `OPTIONS /v2/{proxy+}` usan
autorización NONE exclusivamente para las preconsultas CORS, aprobadas por el
usuario. El BFF permite OPTIONS con origen `http://localhost:3000`, métodos
GET/POST/PUT/DELETE/OPTIONS y cabeceras Authorization/Content-Type. Las rutas ANY
v1/v2 conservan JWT. Se verificó OPTIONS 200 y GET sin token 401.

Conectar mediante un VPC link y un ALB **interno**, con listener HTTP 8080,
en las subredes subnet-095e1839e4704580d y subnet-075349b9161714afa.
El target es Solicitudes/BFF i-0f0fbfd20b3f8380a, puerto 8080. Sobrescribir la ruta
de integración con `$request.path` para no enviar el prefijo del stage al BFF.

Crear dos SG nuevos: `mesatech-ep3-vpclink` y `mesatech-ep3-alb`.
ALB 8080 acepta sólo el SG del VPC link; el SG de Solicitudes/BFF acepta 8080
sólo desde el SG del ALB. El resto de las reglas internas permanecen restringidas.
La comprobación de salud del ALB usa una ruta protegida y admite 401 para detectar
que el BFF responde sin deshabilitar su autenticación.

El ALB, VPC link y solicitudes de API Gateway consumen el presupuesto del
laboratorio. Conservar IDs y URL en el inventario; no modificar recursos ajenos.

## Verificación

Sin token: HTTP 401. Con token de Entra ID y rol autorizado: operación v1/v2.
Las evidencias finales deben mostrar ambas comprobaciones y la integración
privada, además de la creación React y su persistencia real.

Fuentes: documentación oficial de AWS sobre integraciones privadas de HTTP APIs
(https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-develop-integrations-private.html)
y API create_integration de Boto3
(https://docs.aws.amazon.com/boto3/latest/reference/services/apigatewayv2/client/create_integration.html).
