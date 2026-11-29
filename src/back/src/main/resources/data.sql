INSERT INTO todos (id, name, description, completed) VALUES
  ('0196b5a0-0000-7000-8000-000000000001', '買い物に行く', '食材の買い物', FALSE),
  ('0196b5a0-0000-7000-8000-000000000002', 'ITの勉強', 'Spring Bootの勉強', FALSE),
  ('0196b5a0-0000-7000-8000-000000000003', '部屋の掃除', '', TRUE)
ON CONFLICT (id) DO NOTHING;
