# Orvexa — Hoja de ruta del proyecto

**Proyecto:** Orvexa  
**Organización:** Campos Industries  
**Producto:** Plataforma de gestión de mantenimiento industrial  
**Versión:** 1.0  
**Estado:** Desarrollo inicial  
**Horizonte:** Evolución incremental

---

# 1. Visión estratégica

Orvexa evolucionará desde una plataforma de gestión de organizaciones y activos industriales hasta convertirse en un sistema integral de gestión del mantenimiento.

El desarrollo seguirá una estrategia incremental:

1. Construir una base técnica segura y estable.
2. Modelar la estructura física de las instalaciones.
3. Implementar los procesos de mantenimiento.
4. Gestionar recursos, repuestos y proveedores.
5. Incorporar monitorización industrial.
6. Desarrollar capacidades avanzadas de análisis y optimización.

Cada etapa deberá apoyarse en funcionalidades previamente implementadas y verificadas.

# 2. Estado actual

| Componente | Estado |
|---|---|
| Repositorio y estructura Java | Implementado |
| Spring Boot | Integrado |
| PostgreSQL | Integrado |
| Flyway | Integrado |
| Organizations | Implementado |
| Users | Hito funcional completado |
| Autenticación persistente | Implementada |
| Autorización multiempresa | Implementada |
| Pruebas PostgreSQL desechable | Superadas |
| Assets | Pendiente |
| Maintenance | Pendiente |
| Workorders | Pendiente |
| Inventory | Pendiente |
| Suppliers | Pendiente |
| Telemetry | Pendiente |
| Audit | Pendiente de consolidación |

El siguiente objetivo de desarrollo es `assets`.

# 3. Fases de desarrollo

## Fase 1 — Fundación tecnológica

**Estado: COMPLETADA**

Objetivo: disponer de una infraestructura técnica preparada para desarrollar el producto.

### Alcance

- Integración de Spring Boot.
- Configuración de Java y Maven.
- Integración de PostgreSQL.
- Configuración de Spring Data JPA.
- Integración de Flyway.
- Organización modular del código.
- Configuración de pruebas automatizadas.
- Normalización de paquetes Java.

### Criterios de finalización

- Proyecto compilable.
- Persistencia funcional.
- Migraciones ejecutables.
- Pruebas reproducibles.
- Configuración externa de credenciales.

## Fase 2 — Organizaciones e identidad

**Estado: HITO FUNCIONAL COMPLETADO**

Objetivo: establecer la identidad de los usuarios y el aislamiento entre organizaciones.

### Alcance

- Creación y gestión de organizaciones.
- Identidad global de usuarios.
- Autenticación mediante cuentas persistidas.
- Hash de contraseñas mediante BCrypt.
- Membresías entre usuarios y organizaciones.
- Roles organizacionales.
- Autorización contextual.
- Gestión de altas y bajas de membresías.
- Conservación de datos heredados.

### Roles iniciales

- OWNER
- ADMIN
- TECHNICIAN
- VIEWER

### Criterios de finalización

- Autenticación funcional.
- Usuarios persistidos en PostgreSQL.
- Acceso restringido por organización.
- Gestión de membresías protegida.
- Baja de una membresía independiente del estado global del usuario.
- Pruebas de seguridad y migración superadas.

## Fase 3 — Assets: gestión de activos industriales

**Estado: PENDIENTE — SIGUIENTE OBJETIVO**

Objetivo: construir el modelo estructural de los activos físicos de cada organización.

Esta fase constituye la base funcional de Orvexa.

### Alcance funcional

- Gestión de plantas industriales.
- Gestión de líneas de producción.
- Gestión de máquinas.
- Gestión de componentes.
- Jerarquía de activos.
- Identificación y clasificación de activos.
- Estados operativos.
- Información técnica.
- Ubicación física.
- Historial básico de modificaciones.

### Jerarquía prevista

```text
Organización
  └── Planta
       └── Línea
            └── Máquina
                 └── Componente
```

### Requisitos técnicos

- UUID como identificador.
- Relaciones jerárquicas consistentes.
- Asociación obligatoria a una organización.
- Restricciones de integridad.
- Autorización multiempresa.
- Migraciones Flyway.
- DTO y validaciones.
- API REST.

### Criterios de finalización

- CRUD de activos funcional.
- Jerarquía consultable.
- Aislamiento entre organizaciones comprobado.
- Integridad referencial validada.
- Pruebas de integración superadas.

## Fase 4 — Maintenance: gestión del mantenimiento

**Estado: PENDIENTE**

Objetivo: gestionar las estrategias de mantenimiento de los activos.

### Alcance funcional

- Planes de mantenimiento preventivo.
- Frecuencias y periodicidades.
- Programación de revisiones.
- Procedimientos de mantenimiento.
- Listas de comprobación.
- Registro de intervenciones.
- Historial de mantenimiento.
- Control de cumplimiento.

### Evolución prevista

El sistema deberá permitir asociar planes de mantenimiento a máquinas y componentes concretos.

También deberá permitir distinguir entre mantenimiento preventivo, correctivo y otras modalidades que se definan durante el modelado funcional.

### Criterios de finalización

- Creación y gestión de planes.
- Asociación con activos.
- Programación de intervenciones.
- Registro de ejecuciones.
- Consulta del historial.
- Pruebas funcionales y de integración.

## Fase 5 — Workorders: órdenes de trabajo

**Estado: PENDIENTE**

Objetivo: gestionar la ejecución real de las intervenciones técnicas.

### Alcance funcional

- Creación de órdenes de trabajo.
- Registro de averías.
- Clasificación de incidencias.
- Asignación de técnicos.
- Priorización de trabajos.
- Estados de ejecución.
- Registro de tareas.
- Observaciones técnicas.
- Tiempos de intervención.
- Costes de mantenimiento.
- Historial de órdenes.

### Ciclo de vida previsto

```text
CREATED
   |
   v
ASSIGNED
   |
   v
IN_PROGRESS
   |
   v
COMPLETED
   |
   v
CLOSED
```

Los estados definitivos y las transiciones permitidas se concretarán durante el diseño del módulo.

### Criterios de finalización

- Órdenes de trabajo funcionales.
- Asignación de responsables.
- Asociación con activos.
- Control de estados.
- Registro de tiempos y costes.
- Trazabilidad de las intervenciones.

## Fase 6 — Inventory