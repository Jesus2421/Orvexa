# Orvexa — Arquitectura del sistema

**Proyecto:** Orvexa  
**Organización:** Campos Industries  
**Tipo:** Plataforma de gestión de mantenimiento industrial  
**Estado:** Desarrollo inicial  
**Documento:** Arquitectura de software

---

## 1. Visión general

Orvexa es una plataforma de gestión de mantenimiento industrial orientada a talleres y pequeñas y medianas empresas industriales.

Su objetivo es centralizar la información relacionada con:

- Organizaciones y usuarios.
- Plantas, líneas de producción, máquinas y componentes.
- Mantenimiento preventivo y correctivo.
- Averías y órdenes de trabajo.
- Inventario y repuestos.
- Proveedores.
- Telemetría y monitorización.
- Auditoría y trazabilidad.

La plataforma se diseña desde el inicio con una arquitectura multiempresa (*multi-tenant*), permitiendo que distintas organizaciones utilicen una misma instalación de Orvexa manteniendo aislados sus datos y permisos.

## 2. Stack tecnológico

| Tecnología | Responsabilidad |
|---|---|
| Java 21 | Lenguaje principal |
| Spring Boot | Framework de aplicación |
| Maven | Gestión de dependencias y construcción |
| Spring Web | API REST |
| Spring Data JPA | Persistencia y acceso a datos |
| Hibernate | ORM |
| Spring Security | Autenticación y autorización |
| BCrypt | Hash de contraseñas |
| PostgreSQL 16 | Base de datos relacional |
| Flyway | Control de versiones del esquema |
| Docker | Contenedorización |
| JUnit / Spring Test | Pruebas automatizadas |

La configuración de persistencia utiliza validación del esquema mediante Hibernate (`ddl-auto=validate`). Las modificaciones estructurales se gestionan mediante migraciones Flyway.

## 3. Arquitectura lógica

Orvexa adopta una arquitectura modular organizada por dominios funcionales.

Cada módulo concentra las responsabilidades relacionadas con una parte concreta del negocio.

```text
com.campossoft.orvexa
│
├── config
│
├── security
│
├── shared
│
├── organizations
│   ├── controller
│   ├── service
│   ├── repository
│   └── entity
│
├── users
│   ├── controller
│   ├── service
│   ├── repository
│   ├── entity
│   ├── dto
│   └── enums
│
├── assets
├── maintenance
├── workorders
├── inventory
├── suppliers
├── telemetry
└── audit
```

### 3.1 Capas de responsabilidad

**Controller**

Expone los endpoints HTTP y gestiona las peticiones y respuestas REST.

**Service**

Contiene las reglas de negocio, coordina operaciones y gestiona las transacciones.

**Repository**

Proporciona el acceso a los datos mediante Spring Data JPA.

**Entity**

Representa las entidades persistentes y su correspondencia con las tablas de PostgreSQL.

**DTO**

Define los contratos de entrada y salida de la API. Evita exponer directamente las entidades de persistencia.

**Security**

Centraliza la autenticación, la autorización y las restricciones de acceso.

## 4. Arquitectura multiempresa

### 4.1 Principio de aislamiento

Cada organización representa un espacio de trabajo independiente.

Los usuarios tienen una identidad global, pero sus permisos dependen de su relación con cada organización.

La relación se implementa mediante `OrganizationMembership`.

```text
                 USERS
                   |
                   | 1:N
                   |
       ORGANIZATION_MEMBERSHIPS
                   |
                   | N:1
                   |
             ORGANIZATIONS
```

Un mismo usuario puede pertenecer a varias organizaciones y disponer de diferentes permisos en cada una.

### 4.2 Identidad global

La entidad `User` representa a una persona dentro de Orvexa.

Sus atributos principales son:

- Identificador UUID.
- Correo electrónico.
- Hash de contraseña.
- Nombre y apellidos.
- Estado de habilitación.
- Fechas de creación y actualización.

El correo electrónico identifica globalmente al usuario.

### 4.3 Membresías

`OrganizationMembership` representa la relación entre una persona y una organización.

Contiene la referencia al usuario, la organización y el rol asignado.

La relación tiene una restricción de unicidad para impedir que un usuario tenga varias membresías duplicadas en una misma organización.

### 4.4 Autorización

Los permisos se evalúan dentro del contexto de la organización.

Criterios establecidos:

- OWNER: propietario de la organización.
- ADMIN: administración de miembros y recursos autorizados.
- Los demás roles disponen de permisos limitados según su responsabilidad.

El acceso al directorio de usuarios está limitado a miembros de la organización. OWNER y ADMIN pueden gestionarlo.

La pertenencia a una organización no concede automáticamente acceso a los datos de las demás.

## 5. Autenticación y seguridad

La autenticación utiliza usuarios persistidos en PostgreSQL.

El flujo lógico es:

1. El usuario proporciona sus credenciales.
2. Spring Security localiza la cuenta.
3. Se verifica la contraseña mediante BCrypt.
4. Se comprueba el estado de habilitación.
5. Se establece la identidad autenticada.
6. La autorización comprueba los permisos correspondientes a la organización solicitada.

### 5.1 Contraseñas

Las contraseñas nunca se almacenan en texto plano.

Se utiliza BCrypt para almacenar y verificar sus hashes.

### 5.2 Autorización multiempresa

La autenticación identifica a la persona.

La membresía determina qué puede hacer dentro de cada organización.

Son dos responsabilidades independientes.

### 5.3 Baja de usuarios

La baja ordinaria de una persona en una organización no elimina su cuenta global.

Se desactiva o revoca únicamente la membresía correspondiente.

La desactivación global de una cuenta es una operación independiente.

No se eliminan físicamente usuarios ni membresías como parte del procedimiento ordinario de baja.

## 6. Persistencia y base de datos

PostgreSQL es el motor relacional principal.

La estructura se administra mediante Flyway.

Las migraciones son incrementales y conservan la información existente.

### 6.1 Estrategia de migraciones

- V1: esquema inicial.
- V2: organizaciones.
- V3: activos.
- V5: evolución del esquema de usuarios para permitir nuevos registros sin depender del campo heredado `full_name`.

La migración V5 forma parte de la evolución del modelo de datos existente.

Las migraciones ya aplicadas no deben modificarse retroactivamente. Los cambios posteriores se implementan mediante nuevas versiones.

### 6.2 Validación del esquema

Hibernate utiliza:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

La creación y modificación de tablas corresponde a Flyway, no a Hibernate.

## 7. Módulos funcionales

| Módulo | Responsabilidad | Estado |
|---|---|---|
| organizations | Gestión de organizaciones | Implementado |
| users | Identidad, autenticación y membresías | Hito funcional completado según pruebas |
| assets | Jerarquía de activos industriales | Pendiente |
| maintenance | Planificación del mantenimiento | Pendiente |
| workorders | Órdenes de trabajo y averías | Pendiente |
| inventory | Inventario y repuestos | Pendiente |
| suppliers | Gestión de proveedores | Pendiente |
| telemetry | Datos y monitorización | Pendiente |
| audit | Trazabilidad de operaciones | Pendiente de consolidación |

### 7.1 Assets

El modelo funcional previsto utiliza la siguiente jerarquía:

```text
Planta
  └── Línea
       └── Máquina
            └── Componente
```

Esta estructura permitirá relacionar las operaciones de mantenimiento con activos físicos concretos.

### 7.2 Maintenance

Gestionará las políticas y planes de mantenimiento preventivo, revisiones y periodicidades.

### 7.3 Workorders

Centralizará las órdenes de trabajo, averías, asignaciones y tareas de intervención.

### 7.4 Inventory

Gestionará repuestos, existencias y movimientos de inventario.

### 7.5 Suppliers

Permitirá administrar proveedores y sus relaciones con las operaciones de mantenimiento.

### 7.6 Telemetry

Proporcionará la infraestructura para incorporar datos procedentes de sensores, equipos industriales y sistemas externos.

### 7.7 Audit

Registrará operaciones relevantes para mantener trazabilidad sobre los cambios realizados en el sistema.

## 8. Estrategia de pruebas

Las pruebas deben verificar tanto el comportamiento de la aplicación como la integridad de los datos.

Se utilizan bases de datos PostgreSQL desechables para las pruebas de integración.

Esto permite:

- Comprobar migraciones Flyway.
- Validar relaciones y restricciones.
- Verificar autenticación.
- Probar autorización multiempresa.
- Comprobar la conservación de datos heredados.
- Evitar modificaciones accidentales de la base de datos de desarrollo.

La verificación general del proyecto se realiza mediante:

```powershell
.\mvnw.cmd clean verify
```

El uso de una base de datos de pruebas independiente es obligatorio para las pruebas que modifican el esquema o los datos.

## 9. Configuración y despliegue

La configuración sensible se gestiona mediante variables de entorno.

Entre ellas:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Las credenciales no deben incluirse en el repositorio Git.

El entorno de desarrollo y el entorno de pruebas deben utilizar configuraciones independientes.

La infraestructura prevista utiliza:

- Servidor Ubuntu.
- PostgreSQL instalado nativamente.
- Docker para los servicios contenedorizados.
- Nginx como servidor web y proxy inverso, cuando corresponda.

El acceso a PostgreSQL debe permanecer restringido a los servicios y equipos autorizados.

## 10. Principios de diseño

Orvexa seguirá estos principios:

1. **Separación de responsabilidades:** cada módulo debe tener límites funcionales claros.
2. **Multi-tenancy desde el diseño:** los datos empresariales deben quedar asociados a su organización.
3. **Seguridad por defecto:** ninguna operación debe considerarse autorizada por ausencia de restricciones.
4. **Persistencia controlada:** Flyway administra el esquema.
5. **Evolución incremental:** los cambios deben preservar los datos existentes.
6. **Trazabilidad:** las operaciones relevantes deben poder auditarse.
7. **Contratos explícitos:** la API utiliza DTO y no expone entidades directamente.
8. **Pruebas reproducibles:** las pruebas de integración no deben depender de datos de producción o desarrollo.

## 11. Decisiones pendientes de consolidación

Las siguientes cuestiones deben documentarse cuando su implementación esté definida:

- Política definitiva de creación de cuentas y registro inicial.
- Flujo de invitación y aceptación de miembros.
- Transferencia de propiedad de organizaciones.
- Gestión de sesiones y estrategia de autenticación definitiva.
- Política de eliminación y conservación de datos.
- Matriz detallada de permisos por rol.
- Estrategia de aislamiento y filtrado de datos en todos los módulos.
- Integración de telemetría industrial.
- Estrategia de copias de seguridad y recuperación.

## 12. Estado del proyecto

Orvexa se encuentra en la fase de construcción de sus módulos fundamentales.

La base técnica ya dispone de:

- Aplicación Spring Boot.
- Persistencia PostgreSQL.
- Migraciones Flyway.
- Gestión de organizaciones.
- Gestión de usuarios.
- Autenticación persistente.
- Autorización basada en membresías.
- Pruebas de integración con PostgreSQL desechable.

El siguiente módulo previsto es `assets`, que establecerá el modelo de activos industriales sobre el que se apoyarán posteriormente mantenimiento y órdenes de trabajo.

---

**Campos