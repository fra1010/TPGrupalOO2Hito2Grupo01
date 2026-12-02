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
* **Unidad de Venta automática:** A partir de la sesión activa (`Authentication`), el controlador identifica automáticamente la `UnidadVenta` asignada al cajero, asegurando que cada cajero opere exclusivamente sobre los pedidos de su propia unidad.
* **Documentación Interactiva:** La API cuenta con anotaciones de **Swagger / OpenAPI 3** (`@Operation`, `@ApiResponses`, `@Parameter`, `@Schema`) para su prueba y visualización.

---

## 🚀 Endpoints Implementados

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
* **`400 Bad Request`**: Si los datos enviados son inválidos o hay un error de negocio (`{"error": "Mensaje de error"}`).

---

### 3. Modificar un Pedido (`PUT /api/pedidos/{idPedido}`)
Actualiza un pedido existente identificándolo mediante el parámetro de ruta `{idPedido}` y enviando los nuevos datos en el cuerpo JSON.

**Ejemplo de solicitud:**
```http
PUT /api/pedidos/5
```

---

### 4. Eliminar un Pedido (`DELETE /api/pedidos/{idPedido}`)
Elimina del sistema el pedido correspondiente al `{idPedido}` indicado en la URL.

**Ejemplo de solicitud:**
```http
DELETE /api/pedidos/5
```

---

## 🛠️ Subir al Repositorio

Una vez guardado este archivo como `README.md` en la raíz del proyecto (`E:\TP_objetos2_hito3_ivan`), ejecutá:

```bash
git add README.md
git commit -m "docs: agregar README del Hito 3 (PedidoApiController)"
git push origin ivan_hito3
```
