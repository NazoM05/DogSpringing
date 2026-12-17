-- =====================================================================
-- Novas colunas da tabela PRODUTO (sintaxe aceita pelo H2 e pelo PostgreSQL).
-- O Hibernate (ddl-auto=update) já cria as colunas a partir da entidade;
-- os ALTER abaixo garantem o mesmo esquema em bancos que já existiam e
-- não fazem nada quando a coluna já está lá (IF NOT EXISTS).
-- =====================================================================
ALTER TABLE produto ADD COLUMN IF NOT EXISTS status BOOLEAN DEFAULT TRUE NOT NULL;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS cor VARCHAR(50);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS colecao VARCHAR(40);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_frente VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_costas VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_modelo VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS imagem_guia_tamanhos VARCHAR(255);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS categoria VARCHAR(20);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS genero VARCHAR(20);
ALTER TABLE produto ADD COLUMN IF NOT EXISTS outlet BOOLEAN DEFAULT FALSE NOT NULL;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS desconto_outlet INTEGER;

-- Cartões salvos: o token do Asaas era único na tabela inteira, mas no sandbox o mesmo cartão gera o mesmo token em
-- contas diferentes (e a 2ª conta não conseguia salvar). Agora é único por conta (uk_cartao_salvo_usuario_token, na entidade).
ALTER TABLE cartao_salvo DROP CONSTRAINT IF EXISTS ukf2hbpqiprlysaghfqvyv1f401;
ALTER TABLE cartao_salvo DROP CONSTRAINT IF EXISTS cartao_salvo_asaas_token_key;

-- =====================================================================
-- Carga inicial do catálogo DogPrinting: 7 peças impressas em 3D, cada uma em 5 cores de filamento
-- (Preto, Branco, Vermelho e Azul em PLA; Dourado em PLA Silk, R$ 5,00 a mais).
-- INSERT ... WHERE NOT EXISTS: só cria o produto que ainda não existe (o nome é único). Produto que já está
-- no banco NÃO é alterado: preço, status, cor etc. editados pelo admin sobrevivem a reinícios. H2 e PostgreSQL.
-- Coleções: CARD_GAMES, GEEK e CASA (Produto.COLECAO_*). outlet = TRUE aparece só na página Outlet.
-- Foto: uma por cor (imagem_frente); sem verso, a galeria e o card mostram só a frente.
-- =====================================================================
INSERT INTO produto (nome, tamanho, preco, tipo, imagem_frente, status, cor, categoria, genero, colecao, outlet, desconto_outlet, descricao)
SELECT v.* FROM (VALUES
    ('Case Commander +100 Preto', 'Único', 89.90, 'PLA', 'case-commander-preto.png', TRUE, 'Preto', 'CASE', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Deck box para até 100 cartas com sleeves, no formato Commander. Tampa de encaixe firme e espaço para dados e contadores.'),
    ('Case Commander +100 Branco', 'Único', 89.90, 'PLA', 'case-commander-branco.png', TRUE, 'Branco', 'CASE', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Deck box para até 100 cartas com sleeves, no formato Commander. Tampa de encaixe firme e espaço para dados e contadores.'),
    ('Case Commander +100 Vermelho', 'Único', 89.90, 'PLA', 'case-commander-vermelho.png', TRUE, 'Vermelho', 'CASE', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Deck box para até 100 cartas com sleeves, no formato Commander. Tampa de encaixe firme e espaço para dados e contadores.'),
    ('Case Commander +100 Azul', 'Único', 89.90, 'PLA', 'case-commander-azul.png', TRUE, 'Azul', 'CASE', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Deck box para até 100 cartas com sleeves, no formato Commander. Tampa de encaixe firme e espaço para dados e contadores.'),
    ('Case Commander +100 Dourado', 'Único', 94.90, 'PLA Silk', 'case-commander-dourado.png', TRUE, 'Dourado', 'CASE', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Deck box para até 100 cartas com sleeves, no formato Commander. Tampa de encaixe firme e espaço para dados e contadores. Acabamento acetinado do filamento PLA Silk.'),
    ('Contadores Spindown (6 un.) Preto', 'Único', 24.90, 'PLA', 'contadores-spindown-preto.png', TRUE, 'Preto', 'CONTADOR', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Seis contadores giratórios de 1 a 20 para marcar vida e marcadores durante a partida.'),
    ('Contadores Spindown (6 un.) Branco', 'Único', 24.90, 'PLA', 'contadores-spindown-branco.png', TRUE, 'Branco', 'CONTADOR', 'UNISSEX', 'CARD_GAMES', TRUE, 15, 'Seis contadores giratórios de 1 a 20 para marcar vida e marcadores durante a partida.'),
    ('Contadores Spindown (6 un.) Vermelho', 'Único', 24.90, 'PLA', 'contadores-spindown-vermelho.png', TRUE, 'Vermelho', 'CONTADOR', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Seis contadores giratórios de 1 a 20 para marcar vida e marcadores durante a partida.'),
    ('Contadores Spindown (6 un.) Azul', 'Único', 24.90, 'PLA', 'contadores-spindown-azul.png', TRUE, 'Azul', 'CONTADOR', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Seis contadores giratórios de 1 a 20 para marcar vida e marcadores durante a partida.'),
    ('Contadores Spindown (6 un.) Dourado', 'Único', 29.90, 'PLA Silk', 'contadores-spindown-dourado.png', TRUE, 'Dourado', 'CONTADOR', 'UNISSEX', 'CARD_GAMES', FALSE, NULL, 'Seis contadores giratórios de 1 a 20 para marcar vida e marcadores durante a partida. Acabamento acetinado do filamento PLA Silk.'),
    ('Suporte de Celular Pokébola Preto', 'Único', 34.90, 'PLA', 'suporte-pokebola-preto.png', TRUE, 'Preto', 'SUPORTE', 'UNISSEX', 'GEEK', FALSE, NULL, 'Suporte de mesa para celular inspirado na Pokébola, com apoio inclinado para vídeos e chamadas.'),
    ('Suporte de Celular Pokébola Branco', 'Único', 34.90, 'PLA', 'suporte-pokebola-branco.png', TRUE, 'Branco', 'SUPORTE', 'UNISSEX', 'GEEK', FALSE, NULL, 'Suporte de mesa para celular inspirado na Pokébola, com apoio inclinado para vídeos e chamadas.'),
    ('Suporte de Celular Pokébola Vermelho', 'Único', 34.90, 'PLA', 'suporte-pokebola-vermelho.png', TRUE, 'Vermelho', 'SUPORTE', 'UNISSEX', 'GEEK', FALSE, NULL, 'Suporte de mesa para celular inspirado na Pokébola, com apoio inclinado para vídeos e chamadas.'),
    ('Suporte de Celular Pokébola Azul', 'Único', 34.90, 'PLA', 'suporte-pokebola-azul.png', TRUE, 'Azul', 'SUPORTE', 'UNISSEX', 'GEEK', FALSE, NULL, 'Suporte de mesa para celular inspirado na Pokébola, com apoio inclinado para vídeos e chamadas.'),
    ('Suporte de Celular Pokébola Dourado', 'Único', 39.90, 'PLA Silk', 'suporte-pokebola-dourado.png', TRUE, 'Dourado', 'SUPORTE', 'UNISSEX', 'GEEK', FALSE, NULL, 'Suporte de mesa para celular inspirado na Pokébola, com apoio inclinado para vídeos e chamadas. Acabamento acetinado do filamento PLA Silk.'),
    ('Chaveiro Pikachu 3D Preto', 'Único', 17.90, 'PLA', 'chaveiro-pikachu-preto.png', TRUE, 'Preto', 'CHAVEIRO', 'UNISSEX', 'GEEK', FALSE, NULL, 'Chaveiro leve impresso em 3D, com argola de metal inclusa.'),
    ('Chaveiro Pikachu 3D Branco', 'Único', 17.90, 'PLA', 'chaveiro-pikachu-branco.png', TRUE, 'Branco', 'CHAVEIRO', 'UNISSEX', 'GEEK', FALSE, NULL, 'Chaveiro leve impresso em 3D, com argola de metal inclusa.'),
    ('Chaveiro Pikachu 3D Vermelho', 'Único', 17.90, 'PLA', 'chaveiro-pikachu-vermelho.png', TRUE, 'Vermelho', 'CHAVEIRO', 'UNISSEX', 'GEEK', FALSE, NULL, 'Chaveiro leve impresso em 3D, com argola de metal inclusa.'),
    ('Chaveiro Pikachu 3D Azul', 'Único', 17.90, 'PLA', 'chaveiro-pikachu-azul.png', TRUE, 'Azul', 'CHAVEIRO', 'UNISSEX', 'GEEK', TRUE, 20, 'Chaveiro leve impresso em 3D, com argola de metal inclusa.'),
    ('Chaveiro Pikachu 3D Dourado', 'Único', 22.90, 'PLA Silk', 'chaveiro-pikachu-dourado.png', TRUE, 'Dourado', 'CHAVEIRO', 'UNISSEX', 'GEEK', FALSE, NULL, 'Chaveiro leve impresso em 3D, com argola de metal inclusa. Acabamento acetinado do filamento PLA Silk.'),
    ('Vaso Geométrico DogPlanter Preto', 'P,M,G', 44.90, 'PLA', 'vaso-geometrico-preto.png', TRUE, 'Preto', 'DECORACAO', 'UNISSEX', 'CASA', FALSE, NULL, 'Vaso de faces geométricas para suculentas e plantas pequenas. Disponível em três tamanhos de impressão.'),
    ('Vaso Geométrico DogPlanter Branco', 'P,M,G', 44.90, 'PLA', 'vaso-geometrico-branco.png', TRUE, 'Branco', 'DECORACAO', 'UNISSEX', 'CASA', FALSE, NULL, 'Vaso de faces geométricas para suculentas e plantas pequenas. Disponível em três tamanhos de impressão.'),
    ('Vaso Geométrico DogPlanter Vermelho', 'P,M,G', 44.90, 'PLA', 'vaso-geometrico-vermelho.png', TRUE, 'Vermelho', 'DECORACAO', 'UNISSEX', 'CASA', FALSE, NULL, 'Vaso de faces geométricas para suculentas e plantas pequenas. Disponível em três tamanhos de impressão.'),
    ('Vaso Geométrico DogPlanter Azul', 'P,M,G', 44.90, 'PLA', 'vaso-geometrico-azul.png', TRUE, 'Azul', 'DECORACAO', 'UNISSEX', 'CASA', TRUE, 20, 'Vaso de faces geométricas para suculentas e plantas pequenas. Disponível em três tamanhos de impressão.'),
    ('Vaso Geométrico DogPlanter Dourado', 'P,M,G', 49.90, 'PLA Silk', 'vaso-geometrico-dourado.png', TRUE, 'Dourado', 'DECORACAO', 'UNISSEX', 'CASA', FALSE, NULL, 'Vaso de faces geométricas para suculentas e plantas pequenas. Disponível em três tamanhos de impressão. Acabamento acetinado do filamento PLA Silk.'),
    ('Organizador de Cabos de Mesa Preto', 'Único', 19.90, 'PLA', 'organizador-cabos-preto.png', TRUE, 'Preto', 'ORGANIZADOR', 'UNISSEX', 'CASA', FALSE, NULL, 'Prende cabos de carregador e fones na borda da mesa para não caírem no chão.'),
    ('Organizador de Cabos de Mesa Branco', 'Único', 19.90, 'PLA', 'organizador-cabos-branco.png', TRUE, 'Branco', 'ORGANIZADOR', 'UNISSEX', 'CASA', FALSE, NULL, 'Prende cabos de carregador e fones na borda da mesa para não caírem no chão.'),
    ('Organizador de Cabos de Mesa Vermelho', 'Único', 19.90, 'PLA', 'organizador-cabos-vermelho.png', TRUE, 'Vermelho', 'ORGANIZADOR', 'UNISSEX', 'CASA', TRUE, 20, 'Prende cabos de carregador e fones na borda da mesa para não caírem no chão.'),
    ('Organizador de Cabos de Mesa Azul', 'Único', 19.90, 'PLA', 'organizador-cabos-azul.png', TRUE, 'Azul', 'ORGANIZADOR', 'UNISSEX', 'CASA', FALSE, NULL, 'Prende cabos de carregador e fones na borda da mesa para não caírem no chão.'),
    ('Organizador de Cabos de Mesa Dourado', 'Único', 24.90, 'PLA Silk', 'organizador-cabos-dourado.png', TRUE, 'Dourado', 'ORGANIZADOR', 'UNISSEX', 'CASA', FALSE, NULL, 'Prende cabos de carregador e fones na borda da mesa para não caírem no chão. Acabamento acetinado do filamento PLA Silk.'),
    ('Suporte de Fone de Ouvido de Mesa Preto', 'Único', 32.90, 'PLA', 'suporte-fone-preto.png', TRUE, 'Preto', 'SUPORTE', 'UNISSEX', 'CASA', FALSE, NULL, 'Suporte de mesa com base pesada para pendurar o headset e liberar espaço.'),
    ('Suporte de Fone de Ouvido de Mesa Branco', 'Único', 32.90, 'PLA', 'suporte-fone-branco.png', TRUE, 'Branco', 'SUPORTE', 'UNISSEX', 'CASA', FALSE, NULL, 'Suporte de mesa com base pesada para pendurar o headset e liberar espaço.'),
    ('Suporte de Fone de Ouvido de Mesa Vermelho', 'Único', 32.90, 'PLA', 'suporte-fone-vermelho.png', TRUE, 'Vermelho', 'SUPORTE', 'UNISSEX', 'CASA', FALSE, NULL, 'Suporte de mesa com base pesada para pendurar o headset e liberar espaço.'),
    ('Suporte de Fone de Ouvido de Mesa Azul', 'Único', 32.90, 'PLA', 'suporte-fone-azul.png', TRUE, 'Azul', 'SUPORTE', 'UNISSEX', 'CASA', FALSE, NULL, 'Suporte de mesa com base pesada para pendurar o headset e liberar espaço.'),
    ('Suporte de Fone de Ouvido de Mesa Dourado', 'Único', 37.90, 'PLA Silk', 'suporte-fone-dourado.png', TRUE, 'Dourado', 'SUPORTE', 'UNISSEX', 'CASA', FALSE, NULL, 'Suporte de mesa com base pesada para pendurar o headset e liberar espaço. Acabamento acetinado do filamento PLA Silk.')
) AS v(nome, tamanho, preco, tipo, imagem_frente, status, cor, categoria, genero, colecao, outlet, desconto_outlet, descricao)
WHERE NOT EXISTS (SELECT 1 FROM produto p WHERE p.nome = v.nome);

-- Data de cadastro para o selo "Novo" e o carrossel de Novidades (só preenche se estiver vazia).
UPDATE produto SET criado_em = CURRENT_TIMESTAMP WHERE criado_em IS NULL;

-- Contas: NÃO são criadas aqui. O primeiro administrador vem de ADMIN_INICIAL_EMAIL / ADMIN_INICIAL_SENHA
-- (AdministradorInicial.java); no perfil dev, UsuariosDevInitializer cria admin, separador e user.
-- Bancos que já existiam: desativa qualquer conta que ainda use o hash da senha de teste antiga.
UPDATE USUARIO SET ativo = FALSE
 WHERE senha = '$2a$10$oz8mJWjsca2yd5hdU5pvzO123repm3JNyZ9fxbFzMs5wVaaccsiZG';

-- =====================================================================
-- ESTOQUE POR TAMANHO: fica NO FIM das cargas de produtos. Uma linha em PRODUTO_ESTOQUE para cada tamanho
-- que o produto oferece (coluna tamanho, separada por vírgula). Quantidade calculada a partir do id e da
-- posição do tamanho (2 a 25 unidades; Outlet: 1 a 5), com no máximo um tamanho esgotado por produto
-- ('Único' nunca zera). Aplicado UMA vez por banco (marcador em SEED_CONTROLE); depois disso só insere
-- tamanhos ausentes e nunca sobrescreve quantidades (baixas de vendas e ajustes do admin ficam).
-- =====================================================================
CREATE TABLE IF NOT EXISTS seed_controle (chave VARCHAR(80) PRIMARY KEY);

DELETE FROM produto_estoque
 WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'estoque-dog-v1');

INSERT INTO produto_estoque (produto_id, tamanho, quantidade)
SELECT p.id, t.tamanho,
       CASE WHEN t.tamanho <> 'Único' AND MOD(p.id * 5 + t.ordem * 3, 7) = 0 THEN 0
            WHEN p.outlet = TRUE THEN MOD(p.id * 3 + LENGTH(t.tamanho) * 2 + ASCII(t.tamanho), 5) + 1
            ELSE MOD(p.id * 7 + t.ordem * 5, 24) + 2 END
  FROM produto p
 CROSS JOIN (SELECT 'Único' AS tamanho, 1 AS ordem
             UNION ALL SELECT 'P', 2
             UNION ALL SELECT 'M', 3
             UNION ALL SELECT 'G', 4) t
 WHERE ',' || REPLACE(p.tamanho, ' ', '') || ',' LIKE '%,' || t.tamanho || ',%'
   AND NOT EXISTS (SELECT 1 FROM produto_estoque e WHERE e.produto_id = p.id AND e.tamanho = t.tamanho);

INSERT INTO seed_controle (chave)
SELECT 'estoque-dog-v1' WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'estoque-dog-v1');

-- =====================================================================
-- IMPRESSÃO 3D (uma vez, marcador 'impressao3d-v1'): materiais de cada peça, ficha técnica e os carretéis
-- iniciais do estoque de filamento. Depois disso, o que o admin mudar no painel fica como está.
-- Dourado já é PLA Silk (o preço cadastrado inclui o Silk); as demais cores aceitam PLA e PETG.
-- =====================================================================
-- Bancos criados antes das etapas Imprimindo/Acabamento: a checagem antiga da coluna recusaria os novos valores
ALTER TABLE pedido DROP CONSTRAINT IF EXISTS pedido_status_check;
ALTER TABLE historico_pedido DROP CONSTRAINT IF EXISTS historico_pedido_status_check;
ALTER TABLE historico_pedido DROP CONSTRAINT IF EXISTS historico_pedido_status_anterior_check;

UPDATE produto SET materiais = CASE WHEN cor = 'Dourado' THEN 'SILK' ELSE 'PLA,PETG' END
 WHERE materiais IS NULL AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');

UPDATE produto SET peso_gramas = 145, tempo_impressao_min = 540, altura_camada_mm = 0.20, preenchimento_pct = 20, dimensoes = '10 x 8 x 7 cm'
 WHERE nome LIKE 'Case Commander%' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 40, tempo_impressao_min = 240, altura_camada_mm = 0.12, preenchimento_pct = 25, dimensoes = '2 x 2 x 2 cm (cada)'
 WHERE nome LIKE 'Contadores Spindown%' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 85, tempo_impressao_min = 300, altura_camada_mm = 0.20, preenchimento_pct = 20, dimensoes = '8 x 8 x 9 cm'
 WHERE nome LIKE 'Suporte de Celular%' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 8, tempo_impressao_min = 45, altura_camada_mm = 0.12, preenchimento_pct = 30, dimensoes = '5 x 4 x 0,5 cm'
 WHERE nome LIKE 'Chaveiro%' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 120, tempo_impressao_min = 420, altura_camada_mm = 0.24, preenchimento_pct = 15, dimensoes = '12 x 12 x 12 cm (tam. M)'
 WHERE nome LIKE 'Vaso Geom%' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 30, tempo_impressao_min = 120, altura_camada_mm = 0.20, preenchimento_pct = 25, dimensoes = '12 x 3 x 2 cm'
 WHERE nome LIKE 'Organizador de Cabos%' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');
UPDATE produto SET peso_gramas = 160, tempo_impressao_min = 600, altura_camada_mm = 0.24, preenchimento_pct = 20, dimensoes = '12 x 10 x 25 cm'
 WHERE nome LIKE 'Suporte de Fone%' AND NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');

INSERT INTO filamento (material, cor, marca, peso_carretel_gramas, restante_gramas, minimo_gramas, atualizado_em)
SELECT v.* FROM (VALUES
    ('PLA', 'Preto', CAST(NULL AS VARCHAR(60)), 1000, 820, 200, CURRENT_TIMESTAMP),
    ('PLA', 'Branco', NULL, 1000, 640, 200, CURRENT_TIMESTAMP),
    ('PLA', 'Vermelho', NULL, 1000, 150, 200, CURRENT_TIMESTAMP),
    ('PLA', 'Azul', NULL, 1000, 900, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Preto', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Branco', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Vermelho', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('PETG', 'Azul', NULL, 1000, 1000, 200, CURRENT_TIMESTAMP),
    ('SILK', 'Dourado', NULL, 1000, 450, 200, CURRENT_TIMESTAMP)
) AS v(material, cor, marca, peso_carretel_gramas, restante_gramas, minimo_gramas, atualizado_em)
WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1')
  AND NOT EXISTS (SELECT 1 FROM filamento);

INSERT INTO seed_controle (chave)
SELECT 'impressao3d-v1' WHERE NOT EXISTS (SELECT 1 FROM seed_controle WHERE chave = 'impressao3d-v1');

-- =====================================================================
-- ENDEREÇOS SALVOS (vários por cliente). Contas que já tinham endereço no perfil ganham esse endereço
-- como o primeiro da lista, já marcado como padrão. Só para quem ainda não tem nenhum endereço salvo,
-- então pode rodar várias vezes. (Ao excluir o último endereço, os campos do perfil também são limpos,
-- então ele não volta sozinho.)
-- =====================================================================
INSERT INTO endereco_usuario (usuario_id, tag, cep, endereco, numero, complemento, bairro, cidade, uf, padrao, criado_em)
SELECT u.id, NULL, u.cep, u.endereco, u.numero, u.complemento, u.bairro, u.cidade, u.uf, TRUE, CURRENT_TIMESTAMP
  FROM usuario u
 WHERE (u.cep IS NOT NULL OR u.endereco IS NOT NULL)
   AND NOT EXISTS (SELECT 1 FROM endereco_usuario e WHERE e.usuario_id = u.id);
