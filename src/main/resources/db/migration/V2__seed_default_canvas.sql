-- The client cannot create canvases yet, so we'll be seeding one to begin with
INSERT INTO canvases (id, name)
VALUES ('00000000-0000-0000-0000-000000000001', 'Default canvas')
ON CONFLICT (id) DO NOTHING;
