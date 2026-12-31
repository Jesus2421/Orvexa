# Orvexa — Requisitos del sistema

**Proyecto:** Orvexa  
**Organización:** Campos Industries  
**Tipo:** Plataforma de gestión de mantenimiento industrial  
**Versión del documento:** 1.0  
**Estado:** Desarrollo inicial

---

# 1. Propósito

Este documento establece los requisitos funcionales y no funcionales de Orvexa.

Orvexa tiene como objetivo proporcionar una plataforma centralizada para gestionar el mantenimiento de activos industriales, controlar averías, planificar intervenciones y mejorar la trazabilidad de las operaciones.

El sistema estará orientado inicialmente a talleres y pequeñas y medianas empresas industriales.

La plataforma deberá permitir que distintas organizaciones compartan una misma instalación sin acceder a los datos privados de otras empresas.

# 2. Alcance del producto

Orvexa deberá proporcionar las siguientes capacidades:

- Gestión de organizaciones.
- Administración de usuarios y permisos.
- Inventario y jerarquía de activos industriales.
- Planificación de mantenimiento preventivo.
- Gestión de averías y mantenimiento correctivo.
- Administración de órdenes de trabajo.
- Control de inventario y repuestos.
- Gestión de proveedores.
- Integración de datos de telemetría.
- Auditoría y trazabilidad.

El desarrollo será incremental, priorizando primero la identidad, las organizaciones y la estructura de activos.

# 3. Actores del sistema

## 3.1 Usuarios

Personas que utilizan Orvexa para consultar o gestionar información de una o varias organizaciones.

## 3.2 Propietario de organización (OWNER)

Responsable principal de una organización.

Debe poder administrar su organización, gestionar miembros y controlar sus permisos.

## 3.3 Administrador (ADMIN)

Usuario autorizado para gestionar miembros y recursos de su organización, dentro de los permisos establecidos.

## 3.4 Técnico (TECHNICIAN)

Usuario orientado a las operaciones de mantenimiento, intervenciones técnicas y gestión de activos.

## 3.5 Consultor (VIEWER)

Usuario con permisos de consulta, sin capacidad para modificar información operativa.

# 4. Requisitos funcionales

## 4.1 Organizaciones

**Identificador:** ORG

| ID | Requisito | Prioridad |
|---|---|---|
| ORG-001 | El sistema permitirá crear organizaciones. | Alta |
| ORG-002 | Cada organización tendrá un identificador único. | Alta |
| ORG-003 | Una organización tendrá sus propios usuarios y recursos. | Alta |
| ORG-004 | El creador de una organización recibirá el rol OWNER. | Alta |
| ORG-005 | Los datos de una organización estarán aislados de las demás. | Crítica |
| ORG-006 | El sistema permitirá consultar la información de la organización según los permisos del usuario. | Alta |

## 4.2 Usuarios y autenticación

**Identificador:** USR

| ID | Requisito | Prioridad |
|---|---|---|
| USR-001 | El sistema permitirá registrar cuentas de usuario. | Alta |
| USR-002 | Cada usuario tendrá una identidad global independiente de sus organizaciones. | Crítica |
| USR-003 | El correo electrónico será único. | Alta |
| USR-004 | Las contraseñas se almacenarán mediante un algoritmo seguro de hash. | Crítica |
| USR-005 | El sistema autenticará usuarios registrados en PostgreSQL. | Crítica |
| USR-006 | El sistema permitirá consultar información de usuarios autorizados. | Alta |
| USR-007 | El sistema permitirá actualizar los datos del perfil. | Media |
| USR-008 | El sistema permitirá desactivar cuentas globalmente. | Alta |
| USR-009 | El sistema impedirá que las respuestas REST expongan hashes de contraseñas. | Crítica |
| USR-010 | El sistema permitirá que un usuario pertenezca a varias organizaciones. | Crítica |

## 4.3 Membresías y autorización

**Identificador:** MEM

| ID | Requisito | Prioridad |
|---|---|---|
| MEM-001 | Un usuario podrá pertenecer a varias organizaciones. | Crítica |
| MEM-002 | Cada membresía tendrá un rol propio. | Crítica |
| MEM-003 | El sistema impedirá membresías duplicadas para una misma pareja usuario-organización. | Alta |
| MEM-004 | OWNER y ADMIN podrán gestionar miembros de su organización conforme a sus permisos. | Alta |
| MEM-005 | El sistema permitirá retirar un usuario de una organización. | Alta |
| MEM-006 | La baja de una membresía no afectará a las demás organizaciones del usuario. | Crítica |
| MEM-007 | La desactivación global de una cuenta será independiente de la baja de una membresía. | Alta |
| MEM-008 | Un usuario no podrá acceder a organizaciones de las que no sea miembro. | Crítica |
| MEM-009 | Un administrador no podrá modificar privilegios reservados al propietario. | Alta |
| MEM-010 | La organización no podrá quedarse sin un propietario activo. | Alta |

Los roles iniciales serán:

- OWNER
- ADMIN
- TECHNICIAN
- VIEWER

La matriz detallada de permisos deberá mantenerse documentada y probarse mediante pruebas de autorización.

## 4.4 Activos industriales

**Identificador:** AST

El sistema deberá permitir representar la estructura física de una instalación industrial.

La jerarquía prevista será:

```text
Organización
  └── Planta
       └── Línea
            └── Máquina
                 └── Componente
```

| ID | Requisito | Prioridad |
|---|---|---|
| AST-001 | Una organización podrá gestionar varias plantas. | Alta |
| AST-002 | Una planta podrá contener varias líneas. | Alta |
| AST-003 | Una línea podrá contener varias máquinas. | Alta |
| AST-004 | Una máquina podrá contener varios componentes. | Alta |
| AST-005 | Cada activo tendrá un identificador único. | Alta |
| AST-006 | Los activos estarán asociados a una organización. | Crítica |
| AST-007 | El sistema permitirá consultar la jerarquía de activos. | Alta |
| AST-008 | El sistema permitirá actualizar información de los activos. | Alta |
| AST-009 | El sistema permitirá gestionar el estado de los activos. | Alta |
| AST-010 | El historial de mantenimiento podrá asociarse a cada activo. | Alta |

## 4.5 Mantenimiento

**Identificador:** MNT

| ID | Requisito | Prioridad |
|---|---|---|
| MNT-001 | El sistema permitirá crear planes de mantenimiento preventivo. | Alta |
| MNT-002 | Los planes podrán asociarse a activos. | Alta |
| MNT-003 | Se podrán definir periodicidades de mantenimiento. | Alta |
| MNT-004 | El sistema permitirá registrar revisiones e intervenciones. | Alta |
| MNT-005 | Se conservará el historial de mantenimiento. | Alta |
| MNT-006 | Se podrán registrar incidencias y averías. | Alta |
| MNT-007 | Se podrá consultar el estado de cumplimiento de los planes. | Media |

## 4.6 Órdenes de trabajo

**Identificador:** WKO

| ID | Requisito | Prioridad |
|---|---|---|
| WKO-001 | El sistema permitirá crear órdenes de trabajo. | Alta |
| WKO-002 | Las órdenes podrán asociarse a activos. | Alta |
| WKO-003 | Se podrán asignar técnicos responsables. | Alta |
| WKO-004 | Las órdenes tendrán estados de ejecución. | Alta |
| WKO-005 | Se podrán registrar tareas y observaciones. | Alta |
| WKO-006 | Se conservará el historial de cambios. | Alta |
| WKO-007 | Se podrán registrar tiempos y costes de intervención. | Media |

## 4.7 Inventario

**Identificador:** INV

| ID | Requisito