# Trabajo Práctico Grupal 2026: Sistema de Gestión "Epicentro Gourmet"

**Orientación a Objetos II · Hito 2 · Grupo 1**

Aplicación web para gestionar un festival gastronómico: festivales y sus costos, unidades de venta (food trucks y puestos desarmables), empleados, platos, pedidos, liquidación de sueldos y reportes de recaudación y rentabilidad.

## Integrantes del grupo

- Denis Franco Emanuel Flores ([fra1010](https://github.com/fra1010))
- Leandro Ivan Vera ([Lean-IV](https://github.com/Lean-IV))
- Ivan Tolaba ([ivanpablo1989](https://github.com/ivanpablo1989))
- Diego Olmedo ([diego-olm](https://github.com/diego-olm))

---

## Índice

1. [Tecnologías](#tecnologías)
2. [Modelo de dominio](#modelo-de-dominio)
3. [Roles y funcionalidades](#roles-y-funcionalidades)
4. [Casos de uso](#casos-de-uso)
5. [Reglas de negocio](#reglas-de-negocio)
6. [Arquitectura y estructura del proyecto](#arquitectura-y-estructura-del-proyecto)
7. [Puesta en marcha](#puesta-en-marcha)
8. [Usuarios de prueba](#usuarios-de-prueba)
9. [Tests](#tests)

---

## Tecnologías

| Área | Tecnología |
| --- | --- |
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.3.12 (Spring MVC) |
| Vistas | Thymeleaf + `thymeleaf-extras-springsecurity6`, Bootstrap, jQuery |
| Persistencia | Spring Data JPA (Hibernate) + MySQL (`mysql-connector-j` 8.2.0) |
| Seguridad | Spring Security 6 (login por formulario, contraseñas con BCrypt, seguridad por métodos con `@PreAuthorize`) |
| Validación | Spring Validation (Jakarta Bean Validation) |
| Mapeo de objetos | ModelMapper 3.2.0 |
| Correo | Spring Mail (SMTP de Gmail) |
| PDF | OpenPDF 3.0.5 (recibos de sueldo) |
| Utilidades | Lombok |
| Build | Maven (incluye Maven Wrapper, Maven 3.9.9) |

---

## Modelo de dominio

![Diagrama de clases](uml/Diagrama%20Hito%202v3.jpg)

El diagrama fuente editable está en [`uml/Diagrama Hito 2v3.drawio`](uml/Diagrama%20Hito%202v3.drawio).

- **Festival**: tiene un período (`fechaInicio` – `fechaFin`), una temporada y un **Costo** asociado (1 a 1) con los valores base para calcular cánones y sueldos.
- **UnidadVenta** (abstracta): pertenece a un festival, tiene un responsable (`User`), un código único de 10 caracteres alfanuméricos (autogenerado al registrarla desde el formulario), empleados, platos y pedidos. Se especializa en:
  - **FoodTruck**: patente y si tiene conexión eléctrica.
  - **PuestoDesarmable**: cantidad de carpas y tiempo de montaje.
- **Empleado** (con baja lógica): se especializa en **Cajero** (turno `MANANA`/`NOCHE` y antigüedad) y **Cocinero** (categoría `COCINERO`, `COCINERO_AYUDANTE` o `LAVAPLATOS`, y tarea especial).
- **Plato**, **Pedido** e **ItemPedido**: el catálogo de cada unidad y las ventas realizadas.
- **User** y **UserRole**: cuentas de acceso. Cada usuario tiene exactamente un rol (`ADMIN`, `RESPONSABLE` o `EMPLEADO`).

La herencia de `Empleado` y de `UnidadVenta` se mapea con la estrategia `JOINED` de JPA.

---

## Roles y funcionalidades

El rol de cada usuario sale de `UserRole`. Además, los empleados que son **cajeros** reciben la autoridad adicional `CAJERO`, que habilita las pantallas de pedidos y cierre de caja.

### Visitante (sin sesión)

| Funcionalidad | Ruta |
| --- | --- |
| Inicio con los festivales activos | `/` · `/index` |
| Registrar una unidad de venta junto con su usuario responsable | `/unidadVenta/formulariounidadventa` |
| Iniciar sesión | `/login` |

### Administrador (`ADMIN`)

| Funcionalidad | Ruta |
| --- | --- |
| Ver festivales activos y finalizados | `/index` |
| Crear un festival con sus costos | `/festival/new` |
| Unidades de venta de un festival | `/festival/{id}/unidades` · `/festival/{id}/unidades/lista` |
| Ranking de unidades por recaudación | `/festival/{id}/ranking` |
| Unidades con mayor canon (parámetro `x`, por defecto 3) | `/festival/{id}/mayores-canon?x=3` |

### Responsable de unidad (`RESPONSABLE`)

| Funcionalidad | Ruta |
| --- | --- |
| Listado de empleados con filtros combinables, activación y desactivación | `/responsable/empleados` |
| Alta y edición de empleados | `/empleado/new` · `/empleado/edit/{id}` |
| Listado y alta de platos | `/responsable/platos` · `/responsable/platos/nuevo` |
| Menú de reportes | `/responsable/reportes` |
| Canon de la unidad | `/responsable/canon` |
| Sueldos (haberes) por período | `/responsable/haberes` |
| Recaudación por plato | `/responsable/recaudacion` |
| Rentabilidad por período | `/responsable/rentabilidad` |
| Plato estrella | `/responsable/plato-estrella` |

### Empleado (`EMPLEADO`)

| Funcionalidad | Ruta |
| --- | --- |
| Mi información y unidad asignada | `/empleado/mi-informacion` |
| Mi recibo de sueldo | `/empleado/sueldo` |
| Descargar el recibo en PDF | `/empleado/sueldo/pdf` |

### Cajero (empleado con autoridad `CAJERO`)

| Funcionalidad | Ruta |
| --- | --- |
| Registrar un pedido | `/pedido/new` |
| Listar pedidos por día y buscar por número | `/pedido` |
| Cierre de caja por fecha | `/empleado/cierre-caja` |

---

## Casos de uso

Cada caso de uso se desarrolló en una rama propia, con el formato `CU<NombreDelCasoDeUso><Integrante>`, y se integró al proyecto mediante un Pull Request.

### Diego Olmedo
- [CUTraerEmpleadoUnidadVentaDiegoOlmedo](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/tree/CUTraerEmpleadoUnidadVentaDiegoOlmedo)
- [CUCalcularHaberesDiegoOlmedo](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/tree/CUCalcularHaberesDiegoOlmedo)
- [CUAltaUnidadVentaDiegoOlmedo](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/tree/CUAltaUnidadVentaDiegoOlmedo)
- [CUReporteCanonDiegoOlmedo](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/tree/CUReporteCanonDiegoOlmedo)
- [CUCalcularHaberesEmpleadosUnidadVentaDiegoOlmedo](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/tree/CUCalcularHaberesEmpleadosUnidadVentaDiegoOlmedo)
- [CUSueldoEmpleadoMasimpresionPDFDiegoOlmedo](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/tree/CUSueldoEmpleadoMasimpresionPDFDiegoOlmedo)
- [CUReporteRecaudacionDiegoOlmedo](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/tree/CUReporteRecaudacionDiegoOlmedo)

### Denis Franco Emanuel Flores
- [CUAltaEmpleadoConUsuarioDenisFlores](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/11)
- [CUGestionPedidosDenisFlores](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/22)
- [CUMejoraNavegacionDenisFlores](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/23)
- [CURankingUnidadesDenisFlores](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/24)
- [CUUnidadesMayorCanonDenisFlores](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/25)
- [CUFiltrosEmpleadosDenisFlores](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/26)
- [CUCalculoRentabilidadNeta](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/27)
- [CUAltaPlatosDenisFlores](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/30)

### Ivan Tolaba
- [CUVerInformacionEmpleadoIvanTolaba](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/20)
- [CUPlatoEstrellaIvanTolaba](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/28)
- [CUCierreDeCajaPorDiaIvanTolaba](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/29)

---

## Reglas de negocio

**Canon de una unidad**

- Base: `superficie × costo por superficie` del festival.
- Food truck con conexión eléctrica: se suma el plus de electricidad.
- Puesto desarmable: se resta `tiempo de montaje × costo de montaje`.

**Sueldos**

- Solo se liquidan empleados activos, dentro del período que se superpone con el festival.
- Las quincenas se calculan según los días del período: hasta 15 días cuentan 1, hasta 30 días cuentan 2 y, por encima de eso, `⌊días / 15⌋ + 1`.
- Total a pagar: `quincenas × 0,5 × (sueldo base + plus)`.
- El plus del cajero es `antigüedad × plus por antigüedad`. El del cocinero depende de su categoría (cocinero, ayudante o lavaplatos).
- Si el período incluye fechas posteriores a hoy, los importes se muestran como proyección.

**Rentabilidad**

- `ingresos − costo de los platos vendidos − sueldos − canon proporcional al período`.
- El canon proporcional es `canon total × días del período / días del festival`.

**Pedidos**

- Solo pueden registrarse con la fecha actual y dentro del período del festival.
- Deben tener al menos un ítem, con cantidad mayor a cero y sin repetir el mismo plato.
- Los platos tienen que estar activos y pertenecer a la unidad del cajero.
- El total de cada ítem es `precio de venta × cantidad`.

**Empleados**

- El alta genera una contraseña aleatoria de 12 caracteres y la envía por correo al email del empleado, que pasa a ser su usuario. Si el envío falla, el alta no se realiza.
- El DNI es único, incluso entre empleados inactivos. Para volver a incorporar a uno inactivo hay que activarlo desde el listado.
- Las bajas son lógicas: se desactiva el empleado y se deshabilita su cuenta de usuario.
- Un responsable solo puede gestionar empleados de su propia unidad.

**Otras**

- La fecha de fin de un festival no puede ser anterior a la de inicio.
- El cierre de caja no admite fechas futuras.
- El plato estrella es el más vendido de la unidad; ante empate se ordena por nombre.

---

## Arquitectura y estructura del proyecto

Aplicación en capas: **controllers → services → repositories → entities**, con DTOs para transportar datos hacia y desde las vistas.

```
.
├── pom.xml
├── mvnw / mvnw.cmd              # Maven Wrapper
├── sql/
│   └── script.sql               # Datos de prueba (ver "Puesta en marcha")
├── uml/                         # Diagrama de clases (.drawio y .jpg)
└── src/
    ├── main/
    │   ├── java/com/unla/TPGrupalOO2Hito2Grupo01/
    │   │   ├── configuration/   # SecurityConfiguration, ModelMapperConfig
    │   │   ├── controllers/     # Home, User, Festival, UnidadVenta, Empleado,
    │   │   │                    # Responsable, Plato, Pedido
    │   │   ├── dtos/            # DTOs de formularios y reportes
    │   │   ├── entities/        # Entidades JPA y enums
    │   │   ├── helpers/         # ViewRouteHelper (nombres de vistas y rutas)
    │   │   ├── repositories/    # Spring Data JPA (consultas JPQL con proyección a DTO)
    │   │   ├── services/        # Interfaces I*
    │   │   │   └── implementation/
    │   │   └── utilidades/      # ReciboPdfService (generación de PDF)
    │   └── resources/
    │       ├── application.yml
    │       ├── static/          # CSS, JS, Bootstrap y jQuery
    │       └── templates/       # Vistas Thymeleaf por módulo
    └── test/                    # Test de carga del contexto
```

---

## Puesta en marcha

### Requisitos

- JDK 21
- MySQL 8
- Una cuenta de Gmail con una contraseña de aplicación, necesaria para que el alta de empleados pueda enviar las credenciales por correo. Sin correo configurado no se pueden dar de alta empleados.
- Maven no hace falta instalarlo: el proyecto incluye `mvnw`.

### 1. Crear la base de datos

El script de datos de prueba apunta a una base llamada `test`:

```sql
CREATE DATABASE test CHARACTER SET utf8mb4;
```

### 2. Configurar las variables de entorno

`application.yml` no contiene credenciales: las toma del entorno.

| Variable | Descripción |
| --- | --- |
| `DB_URL` | URL JDBC de la base, por ejemplo `jdbc:mysql://localhost:3306/test` |
| `DB_USERNAME` | Usuario de MySQL |
| `DB_PASSWORD` | Contraseña de MySQL |
| `MAIL_USERNAME` | Cuenta de Gmail desde la que se envían los correos |
| `MAIL_PASSWORD` | Contraseña de aplicación de esa cuenta |

Linux / macOS:

```bash
export DB_URL="jdbc:mysql://localhost:3306/test"
export DB_USERNAME="root"
export DB_PASSWORD="tu_password"
export MAIL_USERNAME="tu_cuenta@gmail.com"
export MAIL_PASSWORD="tu_password_de_aplicacion"
```

Windows (PowerShell):

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/test"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="tu_password"
$env:MAIL_USERNAME="tu_cuenta@gmail.com"
$env:MAIL_PASSWORD="tu_password_de_aplicacion"
```

> El `.gitignore` excluye `src/main/resources/application-local.yml`, así que también podés guardar tu configuración local en ese archivo y ejecutar con el perfil `local` (`--spring.profiles.active=local`) sin riesgo de subir credenciales.

### 3. Crear las tablas

Hibernate genera el esquema automáticamente (`ddl-auto: update`). Iniciá la aplicación una vez y **detenela** cuando haya arrancado:

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

### 4. Cargar los datos de prueba (opcional)

Ejecutá **completo** el archivo [`sql/script.sql`](sql/script.sql) en MySQL Workbench, con la aplicación detenida. Tené en cuenta lo que indica el propio script:

- Carga los datos mediante un procedimiento almacenado, por lo que el usuario de MySQL necesita permisos `CREATE ROUTINE`, `EXECUTE` y `ALTER ROUTINE`.
- Las tablas deben estar vacías y ser InnoDB (las crea Hibernate en el paso 3). El script no borra datos: si encuentra filas previas, cancela la carga.
- Ante cualquier error SQL revierte todo (`ROLLBACK`) y propaga el error. Conviene configurar Workbench para que detenga la ejecución ante errores y no correr el script por partes.
- Al terminar elimina el procedimiento e incluye consultas de verificación (conteos y controles de consistencia) para revisar que la carga quedó bien.

Contenido cargado:

- 2 festivales (uno activo y otro finalizado), cada uno con su costo.
- 10 unidades de venta, 5 por festival, cada una con su responsable.
- 51 usuarios y 51 roles.
- 40 empleados, todos activos y con cuenta: por unidad, 1 cajero y 3 cocineros (cocinero, ayudante y lavaplatos).
- 50 platos (5 por unidad).
- 4.900 pedidos y 9.800 ítems: 10 pedidos por día por unidad, con 2 ítems por pedido. En el festival de primavera se cargaron pedidos solo del 01/10 al 05/11 (36 días por unidad → 1.800 pedidos en las unidades 1–5); en el de invierno cubren todo el período (62 días por unidad → 3.100 pedidos en las unidades 6–10).

> Los pedidos del festival de primavera van del 01/10 al 05/11/2026 inclusive (el script rechaza pedidos posteriores a esa fecha), y los del festival de invierno cubren todo su período. Desde la aplicación, los pedidos solo se pueden registrar con la fecha del día.

### 5. Ejecutar la aplicación

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

La aplicación queda disponible en <http://localhost:8080>.

Para generar el JAR ejecutable:

```bash
./mvnw clean package
java -jar target/TPGrupalOO2Hito2Grupo01-0.0.1-SNAPSHOT.jar
```

> Las consultas de sueldos usan la función `datediff` de MySQL, por lo que la aplicación está pensada para correr sobre MySQL.

---

## Usuarios de prueba

Disponibles al cargar `sql/script.sql`. **La contraseña de todos los usuarios es `1234`.**

### Cómo ingresar

1. Iniciá la aplicación (ver [Puesta en marcha](#puesta-en-marcha)) y abrí <http://localhost:8080/login>.
2. Completá los campos **Usuario** y **Contraseña** con alguno de los ejemplos de la tabla siguiente.
3. Al ingresar, el sistema te lleva al inicio y el menú muestra solo las opciones que corresponden al rol del usuario.

### Ejemplos de acceso por tipo de usuario

| Tipo de usuario | Usuario | Contraseña | Qué puede hacer |
| --- | --- | --- | --- |
| Administrador | `admin` | `1234` | Ver festivales activos y finalizados, crear festivales y consultar unidades, ranking y mayores cánones |
| Responsable | `responsable1` | `1234` | Gestionar los empleados y platos de su unidad (Burger Wheels) y consultar sus reportes |
| Cajero | `cajero.uv01@tp.test` | `1234` | Registrar y listar pedidos, hacer el cierre de caja, y ver su información y su recibo de sueldo |
| Cocinero | `cocinero.uv01@tp.test` | `1234` | Ver su información y su recibo de sueldo (con descarga en PDF) |
| Ayudante de cocina | `ayudante.uv01@tp.test` | `1234` | Ver su información y su recibo de sueldo (con descarga en PDF) |
| Lavaplatos | `lavaplatos.uv01@tp.test` | `1234` | Ver su información y su recibo de sueldo (con descarga en PDF) |

Los ejemplos pertenecen a la **unidad 1** (Burger Wheels). Para probar otra unidad, cambiá el número del usuario: `responsable2`, `cajero.uv02@tp.test`, `cocinero.uv03@tp.test`, y así hasta la 10.

> **Para registrar pedidos**, usá un cajero de las unidades 1 a 5, que pertenecen al festival activo (primavera, hasta el 30/11/2026). El sistema solo acepta pedidos con la fecha del día y dentro del período del festival, por lo que con las unidades 6 a 10 (invierno, finalizado) el alta de pedidos se rechaza.

### Todos los usuarios cargados

| Usuario | Rol | Descripción |
| --- | --- | --- |
| `admin` | `ADMIN` | Administrador del sistema |
| `responsable1` … `responsable10` | `RESPONSABLE` | Responsable de la unidad de venta con el mismo número |
| `cajero.uv01@tp.test` … `cajero.uv10@tp.test` | `EMPLEADO` + `CAJERO` | Cajero de cada unidad |
| `cocinero.uvNN@tp.test` | `EMPLEADO` | Cocinero (`NN` = 01 a 10) |
| `ayudante.uvNN@tp.test` | `EMPLEADO` | Ayudante de cocina |
| `lavaplatos.uvNN@tp.test` | `EMPLEADO` | Lavaplatos |

**Festivales cargados**

| Festival | Período | Estado | Unidades | Pedidos cargados |
| --- | --- | --- | --- | --- |
| Festival Gastronómico Primavera 2026 | 01/10/2026 – 30/11/2026 | Activo | 1 a 5 | 01/10 al 05/11/2026 |
| Festival Gastronómico Invierno 2026 | 01/07/2026 – 31/08/2026 | Finalizado | 6 a 10 | Todo el período |

**Costos cargados**

Son los valores de referencia del enunciado multiplicados por 4,5 (primavera) y 4,3 (invierno).

| Concepto | Primavera | Invierno |
| --- | --- | --- |
| Costo por superficie | 2.250 | 2.150 |
| Costo de montaje | 45 | 43 |
| Plus por electricidad | 9.000 | 8.600 |
| Sueldo base | 450.000 | 430.000 |
| Plus por antigüedad | 22.500 | 21.500 |
| Plus cocinero | 675.000 | 645.000 |
| Plus ayudante | 450.000 | 430.000 |
| Plus lavaplatos | 225.000 | 215.000 |

**Unidades de venta**

| N.º | Código | Nombre | Tipo |
| --- | --- | --- | --- |
| 1 | `A7K2M9P4X1` | Burger Wheels | Food truck (con conexión eléctrica) |
| 2 | `B8L3N0Q5Y2` | Tacos al Paso | Food truck |
| 3 | `C9M4P1R6Z3` | Parrilla del Sur | Puesto desarmable |
| 4 | `D0N5Q2S7A4` | Dulce Festival | Puesto desarmable |
| 5 | `E1P6R3T8B5` | Sabores del Mundo | Food truck (con conexión eléctrica) |
| 6 | `F2Q7S4U9C6` | Burger de Invierno | Food truck |
| 7 | `G3R8T5V0D7` | Tacos de Invierno | Food truck (con conexión eléctrica) |
| 8 | `H4S9U6W1E8` | Parrilla de Invierno | Puesto desarmable |
| 9 | `J5T0V7X2F9` | Dulces de Invierno | Puesto desarmable |
| 10 | `K6U1W8Y3G0` | Sabores de Invierno | Food truck |

Para generar el hash BCrypt de otra contraseña se puede ejecutar la clase `TestBCryptPasswordEncoder`, incluida en el proyecto.

---

## Tests

```bash
./mvnw test
```

Actualmente hay un único test (`contextLoads`) que verifica que el contexto de Spring arranca. Como levanta toda la aplicación, requiere tener definidas las variables de entorno de base de datos y correo.


# Hito 3 - API REST: Gestión de Pedidos (`PedidoApiController`)

**Autor / Responsable:** Iván Pablo Tolaba  
**Rama:** `ivan_hito3`  
**Materia:** Objetos 2 - UNLa

---

## 📋 Descripción General

Este hito consiste en el desarrollo e implementación de una API RESTful encargada de gestionar el ciclo de vida completo de los pedidos dentro del sistema.

El componente principal es **`PedidoApiController`**, ubicado en el paquete:
```text
com.unla.TPGrupalOO2Hito2Grupo01.controllers.api
```

Expone todos sus recursos bajo la ruta base:
```text
/api/pedidos
```

### 🔒 Seguridad y Contexto de Negocio
* **Autorización:** Todos los endpoints están protegidos mediante Spring Security (`@PreAuthorize("hasAuthority('CAJERO')")`), por lo que requieren un usuario autenticado con rol **CAJERO**.
* **Unidad de Venta automática:** A partir de la sesión activa (`Authentication`), el controlador identifica automáticamente la `UnidadVenta` asignada al cajero, asegurando que cada usuario opere exclusivamente sobre los pedidos de su propia unidad.
* **Documentación Interactiva:** La API cuenta con anotaciones de **Swagger / OpenAPI 3** (`@Operation`, `@ApiResponses`, `@Parameter`, `@Schema`) para su prueba y visualización.

---

## 🔗 Pull Requests del Hito 3

| Caso de Uso / Alcance | Rama Origen | Pull Request |
| :--- | :--- | :--- |
| Consultar Pedidos (`GET`) | `cuApiGetPedidoIvanTolaba` | [PR #46](https://github.com) |
| Registrar Pedido (`POST`) e integración base | `completar-pedidos-api` | [PR #42](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/42) |
| Modificar Pedido (`PUT`) | `cuApiPutPedidoIvanTolaba` | [PR #43](https://github.com) |
| Eliminar Pedido (`DELETE`) | `cuApiDeletePedidoIvanTolaba` | [PR #47](https://github.com) |

---

## 🚀 Resumen de Endpoints Implementados

| Método HTTP | Endpoint | Código de Éxito | Descripción |
| :--- | :--- | :---: | :--- |
| `GET` | `/api/pedidos` | `200 OK` | Consulta los pedidos de la unidad de venta del cajero, con filtros opcionales. |
| `POST` | `/api/pedidos` | `201 Created` | Registra un nuevo pedido validando los datos mediante `PedidoDTO`. |
| `PUT` | `/api/pedidos/{idPedido}` | `200 OK` | Modifica los datos o ítems de un pedido existente identificado por `idPedido`. |
| `DELETE` | `/api/pedidos/{idPedido}` | `200 OK` / `204` | Elimina un pedido específico del sistema utilizando su `idPedido`. |

---

## 🔍 Detalle de Operaciones y Ejemplos

### 1. Consultar Pedidos (`GET /api/pedidos`)
Obtiene los pedidos asociados a la `UnidadVenta` del cajero autenticado. Permite combinar los siguientes filtros opcionales por *Query Params*:
* `fecha` *(opcional, formato `YYYY-MM-DD`)*: Filtra pedidos de una fecha exacta.
* `numeroPedido` *(opcional, entero)*: Busca un pedido por su número dentro de la unidad.
* `platoId` *(opcional, entero)*: Filtra los pedidos que incluyan un plato específico.

**Ejemplo de solicitud:**
```http
GET /api/pedidos?fecha=2026-11-26&platoId=1
```

**Respuestas posibles:**
* **`200 OK`**: Devuelve una lista de objetos `PedidoRespuestaDTO`, o un mensaje informativo si no hay coincidencias:
  ```json
  {
    "mensaje": "No hay pedidos registrados con los filtros ingresados."
  }
  ```
* **`400 Bad Request`**: Si el cajero no está autenticado o no tiene una unidad de venta asignada.

---

### 2. Registrar un Pedido (`POST /api/pedidos`)
Crea un nuevo pedido asociando los platos y cantidades indicadas en el cuerpo de la petición (`@Valid @RequestBody PedidoDTO`). El sistema asigna automáticamente el `idUnidadVenta` del cajero autenticado.

**Ejemplo de cuerpo de solicitud (`PedidoDTO`):**
```json
{
  "idUnidadVenta": 1,
  "items": [
    {
      "idPlato": 1,
      "cantidad": 2
    },
    {
      "idPlato": 2,
      "cantidad": 1
    },
    {
      "idPlato": 3,
      "cantidad": 3
    }
  ]
}
```

**Respuestas posibles:**
* **`201 Created`**: Devuelve el pedido creado en formato `PedidoRespuestaDTO`.
* **`400 Bad Request`**: Si los datos enviados son inválidos, el stock es insuficiente o hay un error de negocio (`{"error": "Mensaje de error"}`).

---

### 3. Modificar un Pedido (`PUT /api/pedidos/{idPedido}`)
Actualiza un pedido existente identificándolo mediante el parámetro de ruta `{idPedido}` y enviando los nuevos ítems o cantidades en el cuerpo JSON (`PedidoDTO`).

**Ejemplo de solicitud:**
```http
PUT /api/pedidos/5
```

**Ejemplo de cuerpo de solicitud:**
```json
{
  "idUnidadVenta": 1,
  "items": [
    {
      "idPlato": 1,
      "cantidad": 4
    }
  ]
}
```

**Respuestas posibles:**
* **`200 OK`**: Pedido modificado correctamente (`PedidoRespuestaDTO`).
* **`400 Bad Request` / `404 Not Found`**: Si el pedido no existe, no pertenece a la unidad del cajero o los datos son inválidos.

---

### 4. Eliminar un Pedido (`DELETE /api/pedidos/{idPedido}`)
Elimina del sistema el pedido correspondiente al `{idPedido}` indicado en la URL.

**Ejemplo de solicitud:**
```http
DELETE /api/pedidos/5
```

**Respuestas posibles:**
* **`200 OK` / `204 No Content`**: Pedido eliminado correctamente.
* **`400 Bad Request` / `404 Not Found`**: Si el pedido no existe o no pertenece a la unidad del cajero.

---

## 🧪 Cómo probar la API

1. Iniciar la aplicación Spring Boot.
2. Iniciar sesión con un usuario que posea el rol **`CAJERO`** y una **`UnidadVenta`** asignada (por ejemplo, `cajero.uv01@tp.test` / `1234`).
3. Acceder a la interfaz interactiva de **Swagger UI** en el navegador:
   ```text
   http://localhost:8080/swagger-ui/index.html
   ```
4. Desplegar la sección **`Pedidos API`** y probar los endpoints `GET`, `POST`, `PUT` y `DELETE`.

---
---

# API REST - Gestión de Empleados (`EmpleadoRestController`)

**Autor / Responsable:** Denis Franco Flores     
**Ruta base:** `/api/empleados` (`com.unla.TPGrupalOO2Hito2Grupo01.controllers.api`)

## Seguridad y Reglas de Negocio
- **`GET /api/empleados`:** Público. Permite combinar 4 filtros opcionales (`idUnidadVenta`, `apellido`, `activo`, `tipoEmpleado`).
- **`POST`, `PUT` y `DELETE`:** Protegidos con `@PreAuthorize("hasRole('RESPONSABLE')")`. La `UnidadVenta` se obtiene automáticamente del responsable autenticado (`Authentication`): el alta asigna al empleado a su unidad (generando usuario y enviando contraseña por mail) y las modificaciones/bajas validan que el empleado pertenezca a dicha unidad.
- **Manejo de errores:** `ApiExceptionHandler` (aislado con `assignableTypes = EmpleadoRestController.class`) devuelve respuestas JSON para `400`, `401`, `403` y `404`.

## Pull Requests

| Alcance | Responsable | Pull Request |
| :--- | :--- | :--- | 
| ( `GET`, `POST`) | Denis Franco Flores | [PR #32](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/32) |
| ( `PUT`, `DELETE`) y seguridad por unidad | Denis Franco Flores | [PR #49](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/49) |

## Endpoints Implementados

| Método | Endpoint | Acceso | Códigos de Respuesta | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/empleados` | Público | `200`, `400` | Lista empleados filtrando opcionalmente por `idUnidadVenta`, `apellido` (parcial), `activo` (`true`/`false`) y `tipoEmpleado` (`CAJERO`/`COCINERO`). |
| `POST` | `/api/empleados` | `RESPONSABLE` | `201`, `400`, `401`, `403` | Da de alta un `CAJERO` o `COCINERO` en la unidad del responsable logueado (`EmpleadoRequestDTO`), crea su usuario y envía credenciales por email. |
| `PUT` | `/api/empleados/{id}` | `RESPONSABLE` | `200`, `400`, `401`, `403`, `404` | Modifica datos personales y propios del tipo (`EmpleadoUpdateDTO`) de un empleado de la unidad del responsable. |
| `DELETE` | `/api/empleados/{id}` | `RESPONSABLE` | `204`, `401`, `403`, `404` | Realiza la baja lógica del empleado (`activo = false`) y deshabilita su usuario, validando pertenencia a la unidad. |

##  Prueba rápida en Swagger UI
1. Para `GET`, ejecutar directamente desde la sección **`Empleados`** en `/swagger-ui/index.html`.
2. Para `POST`, `PUT` y `DELETE`, iniciar sesión previamente en `/login` con un usuario con rol **`RESPONSABLE`** y volver a Swagger UI en el mismo navegador.

# API REST - Unidades de Venta, Festivales, Haberes y Sesión
 
**Autor / Responsable:** Diego Olmedo
**Controllers:** `UnidadVentaRestController`, `FestivalRestController`, `ResponsableRestController` y `AuthRestController` (`com.unla.TPGrupalOO2Hito2Grupo01.controllers.api`)
**Rutas base:** `/api/unidades-venta`, `/api/festivales`, `/api/responsable` y `/api/auth`
 
## Seguridad y Reglas de Negocio
- **Sesión:** la API usa la misma autenticación que la web (Spring Security con sesión). `POST /api/auth/login` valida contra los mismos usuarios y guarda la sesión en la cookie `JSESSIONID`; las llamadas siguientes desde el mismo navegador ya van autenticadas.
- **`POST /api/unidades-venta`:** público, equivale al alta anónima de la web (`/unidadVenta/crearunidadventa`). Crea la unidad de venta y su responsable (usuario con rol `RESPONSABLE`) en **una sola transacción**: si falla la creación de la unidad, también se deshace el alta del usuario. El festival tiene que existir y estar activo, y según el tipo son obligatorios `patente` (`FOOD_TRUCK`) o `cantidadCarpas` y `tiempo` (`PUESTO_DESARMABLE`). La clave del responsable nunca se devuelve.
- **`GET /api/festivales`:** lista los festivales activos (id, nombre y temporada). Sirve para elegir el `idFestival` del alta de una unidad.
- **`GET /api/festivales/{idFestival}/unidades`:** protegido con `@PreAuthorize("hasRole('ADMIN')")`. Equivale a `/festival/{id}/unidades/lista` de la web.
- **`GET /api/responsable/haberes`:** protegido con `@PreAuthorize("hasRole('RESPONSABLE')")`. La unidad de venta se obtiene automáticamente del responsable autenticado.
- **Formato de errores:** las respuestas de error son JSON con la forma `{ "estado": <código>, "error": "<título>", "descripcion": "<detalle>" }` (`400` por datos inválidos o regla de negocio, `401` sin sesión y `403` sin el rol requerido).
 
## Pull Requests
 
| Alcance | Responsable | Pull Request |
| :--- | :--- | :--- |
| `POST /api/unidades-venta` y `GET` de festivales | Diego Olmedo | [PR #50](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/50) |
| `GET /api/responsable/haberes` y sesión (`login` / `logout`) | Diego Olmedo | [PR #51](https://github.com/fra1010/TPGrupalOO2Hito2Grupo01/pull/51) |
 
## Endpoints Implementados
 
| Método | Endpoint | Acceso | Códigos de Respuesta | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Público | `200`, `400`, `401` | Inicia sesión con `username` y `password` y guarda la cookie de sesión. |
| `POST` | `/api/auth/logout` | Público | `204` | Cierra la sesión actual. |
| `POST` | `/api/unidades-venta` | Público | `201`, `400` | Da de alta una unidad de venta (`FOOD_TRUCK` o `PUESTO_DESARMABLE`) junto con su responsable (`UnidadVentaRequestDTO`). |
| `GET` | `/api/festivales` | Público | `200` | Lista los festivales activos. |
| `GET` | `/api/festivales/{idFestival}/unidades` | `ADMIN` | `200`, `401`, `403`, `404` | Lista las unidades de venta de un festival. |
| `GET` | `/api/responsable/haberes` | `RESPONSABLE` | `200`, `400`, `401`, `403` | Calcula los haberes de los empleados de la unidad del responsable en un período, con filtro opcional por tipo de empleado. |
 
---
 
## Detalle de Operaciones y Ejemplos
 
### 1. Iniciar sesión (`POST /api/auth/login`)
Recibe las credenciales en JSON y usa el mismo `AuthenticationManager` que el login de la web.
 
**Cuerpo de la solicitud:**
```json
{
  "username": "responsable1",
  "password": "claveSegura123"
}
```
 
**Respuestas posibles:**
* **`200 OK`**: sesión iniciada. Devuelve el usuario y sus roles:
  ```json
  {
    "username": "responsable1",
    "roles": ["ROLE_RESPONSABLE"]
  }
  ```
* **`400 Bad Request`**: falta el usuario o la clave.
* **`401 Unauthorized`**: usuario o clave incorrectos:
  ```json
  {
    "estado": 401,
    "error": "Credenciales inválidas",
    "descripcion": "Usuario o clave incorrectos."
  }
  ```
 
`POST /api/auth/logout` invalida la sesión y responde `204 No Content`.
 
---
 
### 2. Alta de una unidad de venta (`POST /api/unidades-venta`)
Crea la unidad y su responsable. El `id` y el `codigo` los genera el sistema.
 
**Cuerpo de la solicitud (food truck):**
```json
{
  "nombre": "Burger Wheels",
  "superficie": 13.50,
  "idFestival": 1,
  "tipoUnidad": "FOOD_TRUCK",
  "patente": "AB101CD",
  "conexion": true,
  "responsable": {
    "username": "responsable1",
    "password": "claveSegura123"
  }
}
```
 
**Cuerpo de la solicitud (puesto desarmable):**
```json
{
  "nombre": "Sabores del Sur",
  "superficie": 20.00,
  "idFestival": 1,
  "tipoUnidad": "PUESTO_DESARMABLE",
  "cantidadCarpas": 2,
  "tiempo": 60,
  "responsable": {
    "username": "responsable2",
    "password": "claveSegura123"
  }
}
```
 
**Respuestas posibles:**
* **`201 Created`**: unidad creada. Solo se informan los campos del tipo elegido:
  ```json
  {
    "idUnidadVenta": 1,
    "nombre": "Burger Wheels",
    "codigo": "FT-001",
    "superficie": 13.5,
    "tipoUnidad": "FOOD_TRUCK",
    "responsable": "responsable1",
    "patente": "AB101CD",
    "conexion": true
  }
  ```
* **`400 Bad Request`**: datos inválidos (nombre vacío, superficie no positiva, falta la patente en un `FOOD_TRUCK`, etc.), tipo de unidad inexistente, usuario ya registrado o festival inexistente / inactivo:
  ```json
  {
    "estado": 400,
    "error": "Datos inválidos",
    "descripcion": "idFestival: El festival es obligatorio"
  }
  ```
 
---
 
### 3. Consultar festivales (`GET /api/festivales`)
Devuelve los festivales activos, para elegir el `idFestival` del alta.
 
**Respuesta `200 OK`:**
```json
[
  {
    "idFestival": 1,
    "nombre": "Festival Gastronómico Primavera 2026",
    "temporada": "Primavera"
  }
]
```
 
---
 
### 4. Unidades de venta de un festival (`GET /api/festivales/{idFestival}/unidades`)
Solo para el rol `ADMIN`.
 
**Ejemplo de solicitud:**
```http
GET /api/festivales/1/unidades
```
 
**Respuestas posibles:**
* **`200 OK`**: lista de unidades del festival (puede estar vacía), con el mismo formato de la respuesta del alta.
* **`401 Unauthorized`**: no hay sesión iniciada.
* **`403 Forbidden`**: el usuario no tiene rol `ADMIN`.
* **`404 Not Found`**: no existe el festival indicado.
 
---
 
### 5. Haberes de mi unidad de venta (`GET /api/responsable/haberes`)
Calcula el recibo de cada empleado activo de la unidad del responsable autenticado. Parámetros opcionales (*Query Params*):
* `desde` *(formato `yyyy-MM-dd`)*: por defecto, el día 1 del mes actual.
* `hasta` *(formato `yyyy-MM-dd`)*: por defecto, hoy. Si supera el fin del festival, se liquida hasta el último día del festival.
* `tipoEmpleado` *(`CAJERO` o `COCINERO`)*: liquida solo ese tipo de empleado. Si no se envía, se liquidan todos (`COCINERO` incluye ayudantes y lavaplatos).
 
**Cálculo:** el sueldo es proporcional a los días del período: `total = bruto × días / 30`, donde `bruto` es el sueldo base más el plus (antigüedad para cajeros, categoría para cocineros) y los días se acotan a las fechas del festival. Por ejemplo, con un bruto de 320.000, un período de 30 días da 320.000 y uno de 15 días da 160.000.
 
**Ejemplo de solicitud:**
```http
GET /api/responsable/haberes?desde=2026-10-01&hasta=2026-10-15&tipoEmpleado=CAJERO
```
 
**Respuestas posibles:**
* **`200 OK`**: período liquidado, indicador de proyección y un recibo por empleado:
  ```json
  {
    "desde": "2026-10-01",
    "hasta": "2026-10-15",
    "proyeccion": false,
    "recibos": [
      {
        "unidadVenta": "Burger Wheels",
        "nombre": "Ana",
        "apellido": "Salas",
        "rol": "CAJERO",
        "categoria": null,
        "liquidadoDesde": "2026-10-01",
        "liquidadoHasta": "2026-10-15",
        "dias": 15,
        "quincenas": 1,
        "meses": 0.5,
        "sueldoBase": 300000,
        "descripcionPlus": "Plus antigüedad",
        "antiguedad": 2,
        "valorPlus": 10000,
        "totalPlus": 20000,
        "bruto": 320000,
        "total": 160000
      }
    ]
  }
  ```
  `proyeccion` es `true` si el período incluye días posteriores a hoy: en ese caso los importes son una proyección.
* **`400 Bad Request`**: `desde` posterior a `hasta`, tipo de empleado inexistente o el responsable no tiene una unidad de venta asignada.
* **`401 Unauthorized`**: no hay sesión iniciada.
* **`403 Forbidden`**: el usuario no tiene rol `RESPONSABLE`.
 
---
 
## Prueba rápida en Swagger UI
1. Abrir `http://localhost:8080/swagger-ui/index.html`.
2. Para el **alta de una unidad de venta** y para **consultar festivales**, ejecutar directamente desde las secciones **`Unidades de venta`** y **`Festivales`**.
3. Para el resto, iniciar sesión primero desde la sección **`Autenticación`** → `POST /api/auth/login` con un usuario con el rol que corresponda (`RESPONSABLE` para los haberes, `ADMIN` para las unidades de un festival).
4. Ejecutar el endpoint en la sección correspondiente. Swagger envía la cookie de sesión automáticamente. Para cambiar de usuario, ejecutar antes `POST /api/auth/logout`.
5. Para los haberes, usar fechas dentro del período del festival (por ejemplo, `desde=2026-10-01&hasta=2026-10-15`): fuera de ese rango, la lista de recibos viene vacía.
