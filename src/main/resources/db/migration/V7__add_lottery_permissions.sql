-- V7: Agregar permisos para el módulo de Lotería
-- Autor: Core Backend Team
-- Descripción: Permisos para consultar sorteos, sincronizar y analizar datos

INSERT INTO permissions (id, name, description, created_at) VALUES
(gen_random_uuid(), 'lottery.read', 'Consultar sorteos de lotería', NOW()),
(gen_random_uuid(), 'lottery.sync', 'Sincronizar sorteos desde sitio oficial', NOW()),
(gen_random_uuid(), 'lottery.analyze', 'Realizar análisis estadísticos', NOW())
ON CONFLICT (name) DO NOTHING;

-- Asignar permisos al rol ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN'
  AND p.name IN ('lottery.read', 'lottery.sync', 'lottery.analyze')
ON CONFLICT DO NOTHING;

-- Asignar permiso de lectura al rol USER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'USER'
  AND p.name = 'lottery.read'
ON CONFLICT DO NOTHING;

