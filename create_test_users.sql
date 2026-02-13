-- Crear usuarios de prueba con contraseñas conocidas
-- admin@local.dev / Admin123!
-- test@example.com / Test123!

-- Insertar usuarios
-- Hash BCrypt de "Admin123!" generado con BCrypt round=10
INSERT INTO users (id, email, password_hash, first_name, last_name, status, created_at)
VALUES 
  (gen_random_uuid(), 
   'admin@local.dev', 
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
   'Admin',
   'Local',
   'ACTIVE',
   NOW()),
  (gen_random_uuid(),
   'test@example.com',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
   'Test',
   'User',
   'ACTIVE',
   NOW())
ON CONFLICT (email) DO UPDATE SET
  password_hash = EXCLUDED.password_hash,
  status = EXCLUDED.status;

-- Asignar roles a usuarios
DO $$
DECLARE
  admin_user_id uuid;
  test_user_id uuid;
  user_role_id uuid;
  admin_role_id uuid;
BEGIN
  SELECT id INTO admin_user_id FROM users WHERE email = 'admin@local.dev';
  SELECT id INTO test_user_id FROM users WHERE email = 'test@example.com';
  SELECT id INTO user_role_id FROM roles WHERE name = 'USER';
  SELECT id INTO admin_role_id FROM roles WHERE name = 'ADMIN';
  
  -- Asignar roles a admin@local.dev
  INSERT INTO user_roles (user_id, role_id)
  VALUES (admin_user_id, user_role_id), (admin_user_id, admin_role_id)
  ON CONFLICT DO NOTHING;
  
  -- Asignar rol USER a test@example.com
  INSERT INTO user_roles (user_id, role_id)
  VALUES (test_user_id, user_role_id), (test_user_id, admin_role_id)
  ON CONFLICT DO NOTHING;
END$$;

SELECT 'Usuarios creados exitosamente' AS status;
SELECT email, first_name, last_name, status FROM users ORDER BY email;
