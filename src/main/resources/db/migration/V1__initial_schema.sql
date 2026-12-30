
-- V1__initial_schema.sql

-- 1. ORGANIZACIONES
CREATE TABLE organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    tax_id VARCHAR(30),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (id),
    UNIQUE (tax_id)
);

-- 2. USUARIOS
CREATE TABLE app_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. RELACIÓN USUARIO - ORGANIZACIÓN
CREATE TABLE organization_memberships (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(30) NOT NULL
        CHECK (role IN (
            'OWNER', 'ADMIN', 'MANAGER',
            'TECHNICIAN', 'VIEWER'
        )),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (organization_id, user_id),
    UNIQUE (organization_id, user_id, id),

    FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    FOREIGN KEY (user_id)
        REFERENCES app_users(id)
);

-- 4. INSTALACIONES
CREATE TABLE sites (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    address TEXT,
    city VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (organization_id, id),

    FOREIGN KEY (organization_id)
        REFERENCES organizations(id)
);

-- 5. ACTIVOS Y MAQUINARIA
CREATE TABLE assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    site_id UUID,
    asset_code VARCHAR(60) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    manufacturer VARCHAR(100),
    model VARCHAR(100),
    serial_number VARCHAR(100),
    installation_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN (
            'ACTIVE', 'INACTIVE', 'UNDER_REPAIR', 'RETIRED'
        )),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (organization_id, id),
    UNIQUE (organization_id, asset_code),

    FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    FOREIGN KEY (organization_id, site_id)
        REFERENCES sites(organization_id, id)
);

-- 6. PLANES DE MANTENIMIENTO
CREATE TABLE maintenance_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    asset_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    interval_days INTEGER NOT NULL CHECK (interval_days > 0),
    next_due_date DATE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (organization_id, id),

    FOREIGN KEY (organization_id, asset_id)
        REFERENCES assets(organization_id, id)
);

-- 7. ÓRDENES DE TRABAJO
CREATE TABLE work_orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    asset_id UUID,
    site_id UUID,
    created_by UUID NOT NULL,
    assigned_to UUID,
    maintenance_plan_id UUID,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    type VARCHAR(30) NOT NULL
        CHECK (type IN (
            'CORRECTIVE', 'PREVENTIVE', 'INSPECTION'
        )),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM'
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    status VARCHAR(25) NOT NULL DEFAULT 'OPEN'
        CHECK (status IN (
            'OPEN', 'ASSIGNED', 'IN_PROGRESS',
            'ON_HOLD', 'COMPLETED', 'CANCELLED'
        )),
    scheduled_at TIMESTAMPTZ,
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (organization_id, id),

    FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    FOREIGN KEY (organization_id, asset_id)
        REFERENCES assets(organization_id, id),

    FOREIGN KEY (organization_id, site_id)
        REFERENCES sites(organization_id, id),

    FOREIGN KEY (organization_id, created_by)
        REFERENCES organization_memberships(organization_id, user_id),

    FOREIGN KEY (organization_id, assigned_to)
        REFERENCES organization_memberships(organization_id, user_id),

    FOREIGN KEY (organization_id, maintenance_plan_id)
        REFERENCES maintenance_plans(organization_id, id)
);

-- 8. TAREAS DE LAS ÓRDENES
CREATE TABLE work_order_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    work_order_id UUID NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    sequence_number INTEGER NOT NULL DEFAULT 1,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at TIMESTAMPTZ,

    FOREIGN KEY (organization_id, work_order_id)
        REFERENCES work_orders(organization_id, id)
        ON DELETE CASCADE
);

-- 9. REGISTRO DE AUDITORÍA
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    actor_user_id UUID,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id UUID,
    details JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    FOREIGN KEY (organization_id, actor_user_id)
        REFERENCES organization_memberships(organization_id, user_id)
);

-- ÍNDICES PARA CONSULTAS FRECUENTES
CREATE INDEX idx_memberships_user
    ON organization_memberships(user_id);

CREATE INDEX idx_assets_org_site
    ON assets(organization_id, site_id);

CREATE INDEX idx_work_orders_org_status
    ON work_orders(organization_id, status);

CREATE INDEX idx_work_orders_org_asset
    ON work_orders(organization_id, asset_id);

CREATE INDEX idx_work_orders_org_assignee
    ON work_orders(organization_id, assigned_to);

CREATE INDEX idx_work_orders_org_scheduled
    ON work_orders(organization_id, scheduled_at);

CREATE INDEX idx_maintenance_plans_due
    ON maintenance_plans(organization_id, next_due_date)
    WHERE active = TRUE;

CREATE INDEX idx_audit_logs_org_created
    ON audit_logs(organization_id, created_at DESC);
