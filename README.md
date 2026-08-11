<div align="center">

# VEHICLE INSURANCE QUOTATION API

### API REST de Cotización de Seguros Vehiculares — banco Ficohsa

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.0-6DB33F)
![Build](https://img.shields.io/badge/Build-Maven-red)
![Base de Datos](https://img.shields.io/badge/Base_de_Datos-MySQL-4479A1)
![Seguridad](https://img.shields.io/badge/Seguridad-JWT_RS256-success)
![API](https://img.shields.io/badge/API-REST-blue)

**Autor:** Alex Gámez  
**Área:** Desarrollo  
**Institución:** banco Ficohsa  
**Fecha de documentación:** Agosto 2026

</div>

---

## 📌 Descripción general

**Vehicle Insurance Quotation API** es una API REST desarrollada para gestionar el flujo básico de cotización de seguros vehiculares.

La solución permite:

- Crear usuarios.
- Validar credenciales.
- Generar tokens JWT.
- Consultar productos de seguros disponibles.
- Crear cotizaciones asociadas al usuario autenticado.
- Validar el acceso a los endpoints protegidos mediante JWT firmado con RSA.

La aplicación se ejecuta localmente en el puerto `8080` y se conecta a un servicio MySQL que puede estar alojado en un servidor externo.

---

## 🎯 Propósito

El objetivo del proyecto es exponer una API sencilla y segura para consultar productos de seguros vehiculares y generar cotizaciones, aplicando autenticación mediante JWT y validaciones sobre las solicitudes recibidas.

---

## 🧰 Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| **Java 17** | Lenguaje principal de desarrollo |
| **Spring Boot 4.1.0** | Framework principal de la API |
| **Spring Web MVC** | Exposición de endpoints REST |
| **Spring Data JPA** | Acceso y persistencia de datos |
| **Spring Security** | Autenticación y protección de endpoints |
| **JWT** | Generación y validación de tokens |
| **RS256** | Firma y validación de JWT mediante RSA |
| **MySQL** | Base de datos |
| **Maven** | Gestión de dependencias y construcción |
| **Lombok** | Reducción de código repetitivo |
| **Postman** | Pruebas de los endpoints |

---

---

## 📦 Estructura de archivos entregados

La carpeta principal contiene los archivos necesarios para levantar y probar el proyecto:

```text
vehicle-insurance-quotation-api/
│
├── vehicle-insurance-quotation-api/
│   ├── src/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   └── ...
│
├── insurance_quotation_database.sql
├── vehicle-insurance-quotation-api.postman_collection.json
├── vehicle-insurance-quotation-api_enviroment.postman_environment.json
└── README.md
```

---

# 🚀 Ejecución local

## 1. Requisitos

Antes de ejecutar el proyecto se necesita:

- Java 17 instalado.
- Acceso al servidor MySQL.
- Maven o el Maven Wrapper incluido en el proyecto.
- Postman para realizar las pruebas.
- Conectividad con la IP donde se encuentra disponible el servicio MySQL.

Para validar Java:

```bash
java -version
```

Debe mostrarse una versión Java 17.

---

## 2. Crear la base de datos

Antes de levantar la aplicación se debe ejecutar el archivo:

```text
insurance_quotation_database.sql
```

El script crea la base de datos:

```text
insurance_quotation
```

También crea las tablas:

| Tabla | Uso |
|---|---|
| `users` | Usuarios que pueden autenticarse |
| `products` | Productos de seguros disponibles |
| `quotations` | Cotizaciones generadas |

Además, el script registra los productos iniciales utilizados para las pruebas.

> El script debe ejecutarse en el servidor MySQL que utilizará la aplicación.

---

## 3. Configurar la conexión a MySQL

La configuración se encuentra en:

```text
src/main/resources/application.properties
```

La conexión debe apuntar a la IP donde se encuentra disponible el servicio MySQL.

```properties
spring.application.name=vehicle-insurance-quotation-api

# CONEXIÓN BASE DE DATOS

spring.datasource.url=jdbc:mysql://<IP_SERVICIO_MYSQL>:3306/insurance_quotation?useSSL=false&serverTimezone=UTC&connectTimeout=5000&socketTimeout=5000
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/HIBERNATE

spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=false
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

# POOL DE CONEXIONES

spring.datasource.hikari.connection-timeout=5000
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.idle-timeout=60000
spring.datasource.hikari.max-lifetime=1800000

# JWT

jwt.private-key=file:jwt-private.pem
jwt.public-key=file:jwt-public.pem
jwt.issuer=vehicle-insurance-quotation-api
jwt.expiration-hours=1
```

Reemplazar:

```text
<IP_SERVICIO_MYSQL>
```

por la IP donde se encuentra el servicio MySQL.

Si las credenciales son diferentes, también se deben actualizar:

```properties
spring.datasource.username=
spring.datasource.password=
```

> `spring.jpa.hibernate.ddl-auto=none` indica que Spring Boot no crea las tablas automáticamente. Por eso es necesario ejecutar primero el script `insurance_quotation_database.sql`.

---

## 4. Configuración JWT

La aplicación utiliza dos llaves RSA:

```text
jwt-private.pem
jwt-public.pem
```

Configuración:

```properties
jwt.private-key=file:jwt-private.pem
jwt.public-key=file:jwt-public.pem
jwt.issuer=vehicle-insurance-quotation-api
jwt.expiration-hours=1
```

| Archivo | Uso |
|---|---|
| `jwt-private.pem` | Firma los JWT generados |
| `jwt-public.pem` | Valida la firma de los JWT recibidos |

Los tokens tienen una duración de:

```text
1 hora
```

> Se debe verificar que ambos archivos existan en la ubicación esperada por la configuración antes de iniciar la aplicación.

---

## 5. Compilar el proyecto

Abrir una terminal dentro de:

```text
vehicle-insurance-quotation-api/vehicle-insurance-quotation-api/
```

En Windows:

```bash
mvnw.cmd clean install
```

Si Maven se encuentra instalado:

```bash
mvn clean install
```

Resultado esperado:

```text
BUILD SUCCESS
```

---

## 6. Ejecutar la aplicación

Con Maven Wrapper:

```bash
mvnw.cmd spring-boot:run
```

O con Maven instalado:

```bash
mvn spring-boot:run
```

También se puede ejecutar directamente desde el IDE utilizando:

```text
VehicleInsuranceQuotationApiApplication
```

La API queda disponible en:

```text
http://localhost:8080
```

> La aplicación corre localmente. La base de datos puede encontrarse en un servidor MySQL externo.

---

# 🧪 Pruebas con Postman

## 7. Importar colección y environment

Importar los siguientes archivos:

```text
vehicle-insurance-quotation-api.postman_collection.json
vehicle-insurance-quotation-api_enviroment.postman_environment.json
```

Después seleccionar el environment:

```text
vehicle-insurance-quotation-api_enviroment
```

El environment contiene la variable:

```text
token
```

Esta variable se utiliza para los endpoints protegidos:

```http
Authorization: Bearer {{token}}
```

---

## 8. Orden recomendado de pruebas

```text
1. Crear Usuario
        ↓
2. Generar Token
        ↓
3. Guardar token en el environment
        ↓
4. Listar Productos
        ↓
5. Crear Cotización
```

---

# 🌐 Endpoints

## 👤 1. Crear Usuario

Crea un nuevo usuario en el sistema.

```http
POST http://localhost:8080/users
```

| Atributo | Valor |
|---|---|
| **Autenticación** | No requerida |
| **Content-Type** | `application/json` |
| **Respuesta esperada** | `201 Created` |

### Petición

```json
{
    "username": "alex",
    "passwordHash": "Password123*",
    "identification": "08011999123499",
    "fullName": "alex Developer",
    "active": true
}
```

### Respuesta

```json
{
    "active": true,
    "createdAt": "2026-08-10T20:28:43.466426",
    "fullName": "alex Developer",
    "id": 1,
    "identification": "08011999123499",
    "updatedAt": "2026-08-10T20:28:43.466426",
    "username": "alex"
}
```

La contraseña no se devuelve en la respuesta y se almacena utilizando BCrypt.

---

## 🔐 2. Generar Token

Valida el usuario y contraseña y genera un JWT.

```http
POST http://localhost:8080/auth/verify
```

| Atributo | Valor |
|---|---|
| **Autenticación** | No requerida |
| **Content-Type** | `application/json` |
| **Respuesta esperada** | `200 OK` |
| **Duración del token** | `1 hora` |

### Petición

```json
{
    "username": "alex",
    "password": "Password123*"
}
```

### Respuesta

```json
{
    "valid": true,
    "expiresInHours": 1,
    "fullName": "alex Developer",
    "tokenType": "Bearer",
    "userId": 1,
    "token": "<JWT_GENERADO>",
    "username": "alex"
}
```

Después de obtener el JWT se debe guardar el valor de:

```text
token
```

en la variable `token` del environment de Postman.

---

## 📋 3. Listar Productos

Devuelve los productos activos disponibles para realizar una cotización.

```http
GET http://localhost:8080/products?page=0&size=2
```

| Atributo | Valor |
|---|---|
| **Autenticación** | `Bearer Token` |
| **Header** | `Authorization: Bearer {{token}}` |
| **Respuesta esperada** | `200 OK` |
| **Paginación** | Sí |

### Parámetros

| Parámetro | Descripción |
|---|---|
| `page` | Número de página |
| `size` | Cantidad de registros por página |

### Respuesta

```json
{
    "content": [
        {
            "active": true,
            "code": "AUTO-BASIC",
            "conditions": "Sujeto a inspección y políticas de suscripción.",
            "coverageType": "BASIC",
            "description": "Cobertura esencial para responsabilidad frente a terceros.",
            "id": 1,
            "maxPrice": 350.00,
            "minPrice": 150.00,
            "name": "Seguro Auto Básico"
        },
        {
            "active": true,
            "code": "AUTO-FULL",
            "conditions": "Sujeto a inspección, valor comercial del vehículo y políticas de suscripción.",
            "coverageType": "FULL",
            "description": "Cobertura completa para el vehículo incluyendo daños propios y responsabilidad frente a terceros.",
            "id": 3,
            "maxPrice": 1200.00,
            "minPrice": 650.00,
            "name": "Seguro Auto Completo"
        }
    ],
    "page": {
        "size": 2,
        "number": 0,
        "totalElements": 3,
        "totalPages": 2
    }
}
```

---

## 🚗 4. Crear Cotización

Crea una nueva cotización para el usuario autenticado.

```http
POST http://localhost:8080/quotations
```

| Atributo | Valor |
|---|---|
| **Autenticación** | `Bearer Token` |
| **Header** | `Authorization: Bearer {{token}}` |
| **Content-Type** | `application/json` |
| **Respuesta esperada** | `201 Created` |

### Petición

```json
{
    "productId": 3,
    "vehicleYear": 2024,
    "vehicleBrand": "Toyota",
    "vehicleModel": "Corolla",
    "vehicleValue": 450000.00
}
```

El `productId` debe corresponder a uno de los productos activos obtenidos desde `/products`.

### Respuesta

```json
{
    "createdAt": "2026-08-10T20:30:12.719724",
    "id": 1,
    "product": {
        "active": true,
        "code": "AUTO-FULL",
        "conditions": "Sujeto a inspección, valor comercial del vehículo y políticas de suscripción.",
        "coverageType": "FULL",
        "description": "Cobertura completa para el vehículo incluyendo daños propios y responsabilidad frente a terceros.",
        "id": 3,
        "maxPrice": 1200.00,
        "minPrice": 650.00,
        "name": "Seguro Auto Completo"
    },
    "quotedPrice": 650.00,
    "referenceCode": "QUO-E260248E79EC",
    "status": "CREATED",
    "updatedAt": "2026-08-10T20:30:12.719724",
    "user": {
        "active": true,
        "createdAt": "2026-08-10T20:28:43.466426",
        "fullName": "alex Developer",
        "id": 1,
        "identification": "08011999123499",
        "updatedAt": "2026-08-10T20:28:43.466426",
        "username": "alex"
    },
    "vehicleBrand": "Toyota",
    "vehicleModel": "Corolla",
    "vehicleValue": 450000.00,
    "vehicleYear": 2024
}
```

El usuario no se envía dentro del body. La aplicación obtiene el usuario desde el JWT validado.

Los siguientes valores también son generados por el backend:

```text
referenceCode
quotedPrice
status
```

---

## 📋 Resumen de endpoints

| Método | Endpoint | JWT | Descripción |
|---|---|---|---|
| `POST` | `/users` | No | Crear usuario |
| `POST` | `/auth/verify` | No | Validar credenciales y generar JWT |
| `GET` | `/products` | Sí | Consultar productos activos |
| `POST` | `/quotations` | Sí | Crear una cotización |

---

# 🛡️ Seguridad

La API utiliza Spring Security y JWT firmado con RSA.

Controles principales:

- Las contraseñas se almacenan utilizando BCrypt.
- El JWT se firma con la llave privada RSA.
- La firma del token se valida con la llave pública RSA.
- Se valida la expiración del token.
- Se valida el `issuer`.
- Se comprueba que el usuario asociado al token continúe activo.
- Los endpoints `/products` y `/quotations` requieren autenticación.
- El token tiene una duración de 1 hora.
- El hash de la contraseña no se devuelve al cliente.

### Header requerido

```http
Authorization: Bearer <JWT>
```

---

# ⚠️ Manejo de errores

La API cuenta con un manejador global de excepciones para mantener una estructura uniforme en los errores.

Ejemplo:

```json
{
    "timestamp": "2026-08-10T20:35:00",
    "status": 401,
    "error": "No autorizado",
    "message": "Token de acceso requerido"
}
```

Entre los errores controlados se encuentran:

| HTTP | Descripción |
|---|---|
| `400` | Solicitud o validación incorrecta |
| `401` | Credenciales o JWT inválido/expirado |
| `403` | Acceso denegado |
| `404` | URL o recurso no encontrado |
| `405` | Método HTTP no permitido |
| `500` | Error interno no controlado |

---

# 🗄️ Base de datos

La base de datos utilizada es:

```text
insurance_quotation
```

### Relación general

```text
users
  │
  │ 1
  │
  └──────── N quotations N ──────── 1 products
```

Cada cotización pertenece a:

- Un usuario.
- Un producto.

El precio cotizado se guarda en `quotations` para conservar el valor utilizado al momento de crear la cotización.

---

# ✅ Consideraciones finales

- Ejecutar primero `insurance_quotation_database.sql`.
- Validar conectividad con la IP donde se encuentra el servicio MySQL.
- Confirmar que las llaves `jwt-private.pem` y `jwt-public.pem` estén disponibles.
- Compilar el proyecto con Java 17.
- La API se ejecuta en `http://localhost:8080`.
- Importar la colección y el environment de Postman.
- Crear primero el usuario.
- Generar el JWT antes de probar endpoints protegidos.
- Utilizar un producto activo para crear la cotización.
- Si el JWT expira, generar uno nuevo desde `/auth/verify`.

---

## 👤 Autor

**Alex Gámez**  
Área de Desarrollo FICOHSA Seguros  
Banco FICOHSA

---

## 🔐 Confidencialidad

Este documento contiene información técnica relacionada con una solución desarrollada para **banco Ficohsa**. Su uso y distribución debe limitarse al propósito para el cual fue entregado.
