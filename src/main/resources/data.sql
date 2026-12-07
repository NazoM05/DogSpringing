INSERT INTO PRODUTO (link_image, nome, valor, estoque, categoria, ativo) 
VALUES 
    ('Case', 'Case Commander +100.', 89.90, 15, 1, true),
    ('Spd', '6x Contadores Spindown', 24.90,  23, 1, true),
    ('vaso', 'Vaso Geométrico DogPlanter', 44.90, 30, 3, true),
    ('Pokebola', 'Suporte de Celular Pokébola', 34.90, 20, 2, true),
    ('Chaveiro', 'Chaveiro Pikachu 3D', 17.90, 20, 2, true),
    ('OrganizadorCabos', 'Organizador de Cabos de Mesa', 19.90, 20, 3, true),
    ('SuporteFone', 'Suporte de Fone de Ouvido de Mesa', 32.90, 30, 3, true);

-- Usuário administrador de demonstração (o mesmo do modal do DogPrinting.html)
INSERT INTO USUARIO (email, senha, nome, nivel, ativo)
VALUES ('admin@dogprinting.com', 'admin123', 'Administrador', 'ADMIN', 'true');
