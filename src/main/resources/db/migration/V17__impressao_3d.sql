-- Impressão 3D: materiais e ficha técnica do produto, material do item do pedido, controle de baixa de filamento
-- no pedido e o estoque de carretéis. Novas etapas (IMPRIMINDO, ACABAMENTO) cabem na coluna status existente.
alter table produto add column if not exists materiais varchar(60);
alter table produto add column if not exists peso_gramas integer;
alter table produto add column if not exists tempo_impressao_min integer;
alter table produto add column if not exists altura_camada_mm numeric(4, 2);
alter table produto add column if not exists preenchimento_pct integer;
alter table produto add column if not exists dimensoes varchar(60);
alter table item_pedido add column if not exists material varchar(10);
alter table pedido add column if not exists filamento_baixado boolean;
alter table pedido drop constraint if exists pedido_status_check;
alter table historico_pedido drop constraint if exists historico_pedido_status_check;
alter table historico_pedido drop constraint if exists historico_pedido_status_anterior_check;

create table if not exists filamento (
    id bigserial primary key,
    material varchar(10) not null,
    cor varchar(50) not null,
    marca varchar(60),
    peso_carretel_gramas integer not null,
    restante_gramas integer not null,
    minimo_gramas integer not null,
    atualizado_em timestamp
);
