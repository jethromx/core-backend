-- Script para verificar y agregar permisos de lotería manualmente
-- Ejecutar este script si la migración V7 no se aplicó correctamente

-- 1. Verificar si los permisos existen
SELECT name, description FROM permissions WHERE name LIKE 'lottery.%';

-- 2. Verificar permisos del rol ADMIN
SELECT r.name as role_name, p.name as permission_name
FROM roles r
JOIN role_permissions rp ON r.id = rp.role_id
JOIN permissions p ON p.id = rp.permission_id
WHERE r.name = 'ADMIN' AND p.name LIKE 'lottery.%';

-- 3. Si los permisos no existen, crearlos:
INSERT INTO permissions (id, name, description, created_at) VALUES
(gen_random_uuid(), 'lottery.read', 'Consultar sorteos de lotería', NOW()),
(gen_random_uuid(), 'lottery.sync', 'Sincronizar sorteos desde sitio oficial', NOW()),
(gen_random_uuid(), 'lottery.analyze', 'Realizar análisis estadísticos', NOW())
ON CONFLICT (name) DO NOTHING;

-- 4. Asignar permisos al rol ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN'
  AND p.name IN ('lottery.read', 'lottery.sync', 'lottery.analyze')
ON CONFLICT DO NOTHING;

-- 5. Asignar permiso de lectura al rol USER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'USER'
  AND p.name = 'lottery.read'
ON CONFLICT DO NOTHING;

-- 6. Verificar que se aplicaron correctamente
SELECT r.name as role_name, COUNT(p.id) as lottery_permissions
FROM roles r
LEFT JOIN role_permissions rp ON r.id = rp.role_id
LEFT JOIN permissions p ON p.id = rp.permission_id AND p.name LIKE 'lottery.%'
WHERE r.name IN ('ADMIN', 'USER')
GROUP BY r.name;

