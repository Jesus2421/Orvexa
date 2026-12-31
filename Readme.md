# TECTRAVA — INDUSTRIAL MANAGEMENT SYSTEMS

**Control y fiabilidad operativa.**

TECTRAVA es una plataforma de gestión de mantenimiento diseñada para centralizar el control de activos, registrar averías, planificar revisiones preventivas y analizar los costes asociados al mantenimiento.

Su objetivo es ayudar a las empresas a mantener el control sobre sus equipos e instalaciones, reducir las interrupciones operativas y mejorar la trazabilidad de las intervenciones técnicas mediante una gestión estructurada de la información.

## Objetivo del proyecto

Desarrollar una solución de software que permita gestionar el ciclo de vida del mantenimiento de los activos de una organización, desde su registro y seguimiento hasta el análisis de incidencias, intervenciones y costes.

TECTRAVA parte de una idea sencilla: **no se puede mejorar la fiabilidad de una operación si no se dispone de información fiable sobre sus activos y su mantenimiento.**

## Funcionalidades previstas

### Gestión de activos
- Registro y clasificación de equipos, máquinas e instalaciones.
- Identificación individual de los activos.
- Consulta de información técnica y estado operativo.
- Historial de averías e intervenciones asociadas a cada activo.

### Gestión de averías
- Registro y seguimiento de incidencias.
- Clasificación por prioridad y estado.
- Documentación de las intervenciones correctivas.
- Trazabilidad de las averías y sus resoluciones.

### Mantenimiento preventivo
- Planificación de revisiones periódicas.
- Definición de tareas de mantenimiento por activo.
- Seguimiento de revisiones pendientes y completadas.
- Registro del historial de mantenimiento preventivo.

### Control de costes
- Registro de costes asociados a las intervenciones.
- Seguimiento de gastos de mantenimiento por activo.
- Consulta del histórico de costes.
- Generación de información para apoyar la toma de decisiones.

> Las funcionalidades anteriores constituyen el alcance previsto del proyecto. Su disponibilidad efectiva dependerá de la implementación de cada módulo.

## Enfoque del sistema

Orvexa busca ofrecer una visión centralizada del mantenimiento mediante cuatro áreas fundamentales:

| Área | Propósito |
|---|---|
| Activos | Saber qué recursos existen y cuál es su estado. |
| Averías | Identificar incidencias y realizar su seguimiento. |
| Prevención | Planificar revisiones antes de que aparezcan problemas. |
| Costes | Conocer el impacto económico del mantenimiento. |

La relación entre estas áreas permitirá construir un historial operativo coherente, donde cada incidencia, revisión e intervención pueda vincularse con el activo correspondiente.

## Público objetivo

Orvexa está orientado principalmente a organizaciones que necesitan estructurar sus procesos de mantenimiento, especialmente:

- Pequeñas y medianas empresas industriales.
- Empresas con maquinaria y equipos técnicos.
- Talleres y empresas de servicios técnicos.
- Organizaciones responsables de instalaciones y equipamiento.
- Negocios que actualmente gestionan el mantenimiento mediante hojas de cálculo o registros dispersos.

## Principios de diseño

El desarrollo de Orvexa se guiará por los siguientes principios:

- **Trazabilidad:** las intervenciones deben dejar un registro consultable.
- **Fiabilidad:** la información debe ser coherente y estar correctamente validada.
- **Mantenibilidad:** el código debe facilitar futuras modificaciones y ampliaciones.
- **Modularidad:** cada área funcional debe tener responsabilidades bien definidas.
- **Usabilidad:** la información importante debe ser fácil de consultar.
- **Escalabilidad:** la arquitectura debe permitir incorporar nuevas capacidades sin rehacer el sistema desde cero.

## Estado del proyecto

**Fase actual:** definición y desarrollo inicial.

Orvexa se encuentra en una etapa de construcción progresiva. La prioridad es establecer una base funcional sólida antes de incorporar características avanzadas.

El desarrollo se organizará por módulos, con especial atención al modelo de datos, las reglas de negocio y la integridad de la información.

## Hoja de ruta

- [ ] Definir los requisitos funcionales y las reglas de negocio.
- [ ] Diseñar el modelo de datos.
- [ ] Implementar el módulo de gestión de activos.
- [ ] Implementar el registro y seguimiento de averías.
- [ ] Desarrollar la planificación del mantenimiento preventivo.
- [ ] Incorporar el registro y análisis de costes.
- [ ] Implementar validaciones y pruebas automatizadas.
- [ ] Preparar documentación técnica y de usuario.
- [ ] Publicar una primera versión estable.

La hoja de ruta se actualizará a medida que avance el desarrollo.

## Tecnologías

La selección definitiva de tecnologías se documentará conforme se establezca la arquitectura del proyecto.

Las decisiones técnicas se tomarán atendiendo a la mantenibilidad, la seguridad, la facilidad de despliegue y las necesidades reales de la aplicación.

## Instalación y ejecución

### Ejecutar localmente

Spring Boot carga la configuración de PostgreSQL desde `.env` al iniciar la aplicación. Asegúrate de que el archivo exista en la raíz del proyecto (puedes copiar `.env.example`) y ejecuta la aplicación con la raíz del proyecto como directorio de trabajo. También puedes definir las variables de base de datos como variables de entorno. La autenticación HTTP Basic usa el correo y la contraseña de una cuenta registrada en la API, no las credenciales de PostgreSQL.

### Ejecutar con Docker

Se requiere Docker Engine y Docker Compose en el servidor.

1. Copia `.env.example` como `.env` y configura las credenciales de PostgreSQL:

   ```bash
   cp .env.example .env
   nano .env
   ```

   Ajusta `DB_URL` si la base de datos no está en `192.168.1.143`.
2. Desde la raíz del proyecto, construye y ejecuta la aplicación:

   ```bash
   docker compose up --build -d
   ```

3. Consulta el arranque y los errores de conexión:

   ```bash
   docker compose logs -f app
   ```

La aplicación queda disponible en el puerto `8080`. Para detenerla, ejecuta `docker compose down`.

El contenedor usa el PostgreSQL existente; no crea otro servidor de base de datos. Al iniciar, Flyway aplica las migraciones pendientes de `src/main/resources/db/migration`, modificando el esquema. Asegúrate de que la cuenta de la aplicación tenga permisos para crear objetos y haz una copia de seguridad antes de aplicar cambios a una base con datos. Al ejecutarse en Docker, la conexión llega desde una IP de la red Docker, no desde la IP de tu PC. PostgreSQL y el firewall deben permitir esa IP o subred, de forma restringida. No compartas ni subas el archivo `.env`; está excluido de Git y del contexto de construcción de la imagen.

### API de organizaciones

La API devuelve DTOs y no expone directamente las entidades JPA. Los endpoints disponibles son:

| Método | Ruta | Acción |
|---|---|---|
| `POST` | `/api/organizations` | Crear una organización |
| `GET` | `/api/organizations` | Listar organizaciones |
| `GET` | `/api/organizations/{id}` | Consultar una organización |
| `GET` | `/api/organizations/search?name=...` | Buscar por nombre |
| `GET` | `/api/organizations/status/{status}` | Filtrar por estado |
| `PUT` | `/api/organizations/{id}` | Reemplazar los campos editables |
| `PATCH` | `/api/organizations/{id}/status?status=...` | Cambiar el estado |

La autenticación HTTP Basic usa cuentas persistidas en `users`. Registra la primera cuenta con `POST /api/users`; al crear una organización autenticado, el creador recibe el rol `OWNER`. Solo las organizaciones de las que el usuario es miembro aparecen en sus consultas; `OWNER` y `ADMIN` pueden modificar sus datos.

Para crear una organización, envía `name` y, opcionalmente, `taxId`:

```json
{
  "name": "Orvexa",
  "taxId": "ORG-001"
}
```

Para `PUT` también se requiere `status` (`ACTIVE`, `SUSPENDED` o `CANCELLED`). El nombre es obligatorio y admite hasta 150 caracteres; `taxId` admite hasta 30 caracteres y debe ser único.

### API de usuarios y membresías

| Método | Ruta | Acción |
|---|---|---|
| `POST` | `/api/users` | Registrar una cuenta |
| `GET` | `/api/users/me` | Consultar la cuenta autenticada |
| `PUT` | `/api/users/me` | Actualizar el perfil propio |
| `GET` | `/api/organizations/{organizationId}/users` | Listar miembros de una organización |
| `POST` | `/api/organizations/{organizationId}/users` | Agregar una cuenta existente como miembro |
| `GET` | `/api/organizations/{organizationId}/users/{userId}` | Consultar un miembro |
| `PUT` | `/api/organizations/{organizationId}/users/{userId}` | Actualizar el perfil de un miembro |
| `DELETE` | `/api/organizations/{organizationId}/users/{userId}` | Desactivar la membresía |

El registro es público; las demás rutas requieren HTTP Basic. Cualquier miembro activo puede consultar el directorio de su organización. `OWNER` y `ADMIN` pueden agregar, actualizar o desactivar miembros; solo `OWNER` puede asignar ese mismo rol. La baja desactiva la membresía y solo desactiva la cuenta si ya no tiene otras membresías activas.

## Contribuciones

Durante la fase inicial, el desarrollo se centrará en definir una arquitectura coherente y consolidar las funcionalidades fundamentales.

Las sugerencias, propuestas de mejora y detecciones de errores podrán utilizarse para orientar futuras iteraciones.

## Licencia

La licencia del proyecto está pendiente de definición.

Hasta que se publique una licencia explícita, no debe asumirse que el código puede utilizarse, modificarse o redistribuirse libremente.

---

**Orvexa — Gestión de mantenimiento**

*Control y fiabilidad operativa.*
