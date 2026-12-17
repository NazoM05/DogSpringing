# AGENTS.md — Instruções para IAs (e pessoas) que trabalham neste projeto

Projeto: loja Spring Boot + Thymeleaf (DogPrinting).
Leia este arquivo **antes de qualquer alteração visual**.

## Regra principal: CSS centralizado em UM único arquivo

Todo o CSS da aplicação fica em:

    src/main/resources/static/css/site.css

E é carregado em **todas** as páginas por um único fragmento Thymeleaf:

    src/main/resources/templates/fragments/css.html  →  fragmento "css"

### Toda página nova deve ter, dentro do `<head>`:

```html
<th:block th:replace="~{fragments/css :: css}"></th:block>
```

Esse fragmento já inclui: fontes do Google (Anton + Montserrat), o `site.css`
e as cores escolhidas em Admin > Configurações. Não adicione mais nada de CSS no `<head>`.

## É proibido

- Criar outro arquivo `.css` (ex.: `admin.css`, `pagina-x.css`, `novo.css`).
- Colocar blocos `<style>` em templates ou fragmentos.
- Usar atributo `style="..."` no HTML ou em HTML montado por JavaScript
  (template strings, `innerHTML`). Crie uma classe em `site.css`.
- Adicionar `<link rel="stylesheet">` direto nas páginas.
- Usar `@import` de outros arquivos CSS dentro do `site.css`.

## Como adicionar ou alterar estilos

1. Abra `static/css/site.css` e localize a seção certa (índice no topo do arquivo).
   Se for uma tela nova, crie uma seção nova no fim, antes de "Utilitários".
2. Use prefixo da tela nas classes específicas (`sep-`, `adm-`, `detalhes-`,
   `checkout-`, `config-`, ...) para não colidir com outras páginas.
3. Reaproveite as variáveis já existentes (`--primary-color`, `--primary-contrast`,
   `--ink`, `--muted`, `--font-body` ...). Não crie cores fixas para algo que o
   cliente pode personalizar no painel.
4. Depois de alterar o `site.css`, **aumente o número de versão** em
   `fragments/css.html` (`@{/css/site.css(v=N)}` → `v=N+1`) para os navegadores
   não usarem a versão antiga em cache.

## Únicas exceções permitidas (dinâmicas, geradas pelo servidor ou pelo usuário)

- `fragments/css.html`: os dois `<style th:utext>` com as cores do tema
  (`site.cssTema`) e as cores personalizadas (`personalizacaoCss`). Eles ficam
  depois do `site.css` de propósito, para as escolhas do painel sobrescreverem o padrão.
- `th:style` que só define valor vindo do banco (ex.: `--cor-produto`, `--cor`,
  cor de amostra do produto). Toda a regra visual continua no `site.css`; o
  atributo apenas entrega a variável.
- JavaScript que muda estado em tempo de execução (`el.style.display`,
  animação de opacidade, escala da prévia) e a prévia ao vivo de cores em
  Admin > Configurações, que injeta o CSS digitado dentro do iframe de prévia.

Se precisar de qualquer outra exceção, prefira sempre uma classe no `site.css`.

## Checklist antes de terminar uma tarefa

- [ ] Nenhum `<style>` novo em `templates/` (fora de `fragments/css.html`).
- [ ] Nenhum `style="` novo em `templates/` ou em scripts.
- [ ] Nenhum arquivo `.css` novo em `static/`.
- [ ] Toda página nova chama `~{fragments/css :: css}` no `<head>`.
- [ ] Versão `v=` do `site.css` aumentada em `fragments/css.html`, se o CSS mudou.
- [ ] `CssCentralizadoTests` passando.

Comandos de conferência rápidos:

```bash
rg -n '<style' src/main/resources/templates | grep -v fragments/css.html
rg -n '(^|[\s<`])style="' src/main/resources/templates src/main/resources/static --glob '!*.svg' --glob '!site.css'
find src/main/resources/static -name '*.css' ! -name site.css
```

Os três devem voltar vazios.

Há também um teste automático que quebra o build se a regra for violada:
`src/test/java/dogs/estilo/CssCentralizadoTests.java`
(rode com `./mvnw test -Dtest=CssCentralizadoTests`). Não desative nem afrouxe esse teste.


## Entrega

- O código vai para o GitHub (`NazoM05/DogSpringing`): uma branch por mudança e PR para a `master`.
- O CI (`.github/workflows/build.yml`) compila, roda `./mvnw test` e sobe a aplicação com PostgreSQL e com H2.
  Em push na `master` ou numa branch `feat/**`, o resumo (erros, testes que falharam e logs) vai para a branch
  `ci-resultados`, para quem não tem acesso à aba Actions.

---

# Plano de desenvolvimento e controle de conclusão

## Origem do projeto

O DogSpringing (loja DogPrinting) foi refeito em 2026-12-15 a partir do código do projeto ELS
(`NazoM05/ELS`, commit `ec504c1`), adaptado para peças impressas em 3D. Tudo o que o ELS já fazia veio junto:
vitrine, coleções e campanhas, Outlet, favoritos, carrinho na conta, checkout com Pix/cartão/boleto pelo Asaas,
cartões e endereços salvos, carteira com cashback, cupons, frete pelo Melhor Envio, pedidos, separação, trocas e
devoluções, avaliações, avise-me, NF-e (Focus NFe ou simulada), e-mails, painel administrativo, personalização,
acessibilidade e páginas de erro. O histórico detalhado de cada funcionalidade está no `AGENTS.md` do ELS.

## 1. Regras obrigatórias de execução (anti-retrabalho)

1. **Consultar antes de implementar:** ler este `AGENTS.md`, verificar o código, os testes,
   a documentação relacionada e o estado atual da tarefa. Não presumir que uma funcionalidade
   está ausente ou pronta apenas pelo nome de uma classe ou tela.
2. **Uma etapa por vez:** trabalhar na menor etapa coerente do plano. Não reimplementar
   algo que já esteja marcado como concluído e tenha evidências válidas.
3. **Atualizar este arquivo no mesmo trabalho:** ao terminar uma etapa, alterar seu status,
   registrar data, resumo objetivo, arquivos/módulos afetados e comandos/testes executados.
   Não deixar a atualização do plano para uma tarefa futura.
4. **Não marcar como concluído só porque o código foi escrito.** Conclusão exige:
   implementação revisada, testes pertinentes executados com sucesso, regressões verificadas
   e documentação/configuração atualizada quando aplicável.
5. **Se não for possível validar:** usar `🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE`, nunca
   marcar como concluído. Registrar exatamente o bloqueio (ex.: JDK ausente, serviço externo
   indisponível, credenciais de homologação ausentes).
6. **Se já estiver pronto:** não repetir a implementação. Conferir evidências; se válidas,
   manter concluído. Se estiver desatualizado ou quebrado, abrir uma tarefa de correção
   específica, sem apagar o histórico.
7. **Mudança de escopo:** novas solicitações devem ser adicionadas como itens novos, com
   justificativa e fase, antes de começar. Não apagar itens concluídos para acomodar escopo novo.
8. **Dependências e segurança:** nunca inserir tokens, senhas, dados pessoais reais ou segredos
   no código, nos testes, neste arquivo ou no ZIP. Usar variáveis de ambiente e dados fictícios.
9. **Persistência do progresso:** preservar este arquivo em todos os ZIPs e branches. Todo agente
   deve atualizar o mesmo checklist; não criar um segundo plano concorrente.
10. **Entrega:** pelo GitHub (branch + PR para a `master`). ZIP só se o responsável pedir.

### Legenda única de status

- `⬜ NÃO INICIADO` — ainda não implementado.
- `🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE` — código existe, mas falta teste, revisão ou validação externa.
- `🟢 CONCLUÍDO E VALIDADO` — critérios de aceite atendidos e evidências registradas.
- `🔴 BLOQUEADO` — depende de decisão, credencial, serviço ou trabalho externo; explicar o motivo.
- `♻️ REABERTO` — item anteriormente concluído que falhou em regressão ou foi invalidado por mudança.

**Regra de marcação:** só trocar para `🟢 CONCLUÍDO E VALIDADO` depois de executar e registrar
os testes. Ao reabrir uma etapa, preservar o motivo e atualizar a evidência.

### Legenda única de status

- `⬜ NÃO INICIADO` · `🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE` · `🟢 CONCLUÍDO E VALIDADO` · `🔴 BLOQUEADO` · `♻️ REABERTO`

## 2. O que é próprio do DogPrinting (diferenças em relação ao ELS)

- Pacote Java `dogs`, aplicação `DogPrintingApplication`, artefato `DogPrinting`.
- Catálogo (`data.sql`): 7 peças, cada uma em 5 cores de filamento. Cada cor é um produto com nome
  "<peça> <cor>" (ex.: "Case Commander +100 Azul"); a página do produto liga as cores da mesma peça
  (`ProdutoService.coresDoModelo`, bolinhas `.detalhes-cor-opcao`). Dourado é PLA Silk (R$ 5,00 a mais).
- Categorias (`model/Categoria`): CASE, CHAVEIRO, CONTADOR, DECORACAO, ORGANIZADOR e SUPORTE. Medidas de
  embalagem por categoria em `EmbalagemFrete` (ajustar com as medidas reais).
- Tamanhos: "Único", P, M e G (escala da impressão). O vaso tem P, M e G; o resto é "Único".
- Gênero não aparece na loja nem no painel (peça 3D não tem público por gênero); a coluna segue no banco como UNISSEX.
- Coleções fixas: Card Games (`/colecao/card-games`), Geek (`/colecao/geek`) e Casa & Escritório
  (`/colecao/casa-e-escritorio`). Diferente do ELS, a home e o Outlet mostram também os produtos de coleção
  (`ProdutoRepository.filtrar` com `colecao` nulo = vitrine inteira).
- Código do pedido começa com `DP-` (antes `EL-`); referências no Asaas com `DOGP-`.
- Marca: `static/brand/logo-dog*.png`, favicon da patinha, paleta marrom/creme (`site.css` `:root` e
  `Aparencia.COR_PADRAO`). Mascote buldogue das páginas de erro mantido.
- Banners e faixas das coleções (`static/img/banner-*.jpg`, `faixa-*.jpg`) gerados a partir das fotos das peças.

### Recursos de impressão 3D (2026-12-17)

- **Material** (`model/Material`: PLA, PETG + R$ 8,00, PLA Silk + R$ 5,00). `Produto.materiais` guarda os oferecidos;
  o primeiro (ordem do enum) é o padrão e já está no preço (`Produto.acrescimoDo` soma só a diferença). O carrinho
  manda `id:tamanho:quantidade:material` (o 4º campo é opcional); `PedidoService.conferir` recusa material não
  oferecido; `ItemPedido.material` guarda o escolhido.
- **Ficha técnica** no produto (peso, tempo de impressão, altura de camada, preenchimento, medidas): cadastro em
  `campos-produto :: impressao3d`, exibição em `detalhes.html` (`.detalhes-ficha`).
- **Etapas de produção**: `StatusPedido.IMPRIMINDO` e `ACABAMENTO` entre PAGO e EM_SEPARACAO, com colunas no quadro
  de separação.
- **Estoque de filamentos** (`/admin/filamentos`, `Filamento`, `FilamentoService`): carretéis por material + cor,
  entrada/uso manual e baixa automática (peso x quantidade) quando o pedido entra em "Imprimindo", uma vez por
  pedido (`Pedido.filamentoBaixado`). Atalho no painel com o número de carretéis acabando.
- Banco: colunas novas criadas pelo Hibernate; `db/migration/V17__impressao_3d.sql` para o perfil prod; `data.sql`
  carrega materiais, ficha técnica e carretéis iniciais uma vez (marcador `impressao3d-v1`).

### Pendências conhecidas

- [ ] Cartazes da "Sessão da Matilha" (`static/img/sessao/`) ainda são paródias de roupas do ELS.
- [ ] Fotos das peças: uma por cor, sem verso nem foto em uso.
- [ ] Medidas reais de embalagem por categoria e NCM das peças (provável 3926.90.90, confirmar com o contador).
- [ ] E-mail de contato padrão (`geral.rodapeEmail`) continua o do ELS; trocar em Configurações › Textos.

## 3. Registro de execução

- 2026-12-15 — Portabilidade do ELS para o DogSpringing (pedido do responsável). Ver seção 2.
  Evidência: CI do GitHub Actions na branch `feat/funcoes-els` (ver `ci-resultados`).
- 2026-12-17 — Recursos de impressão 3D (material, ficha técnica, etapas de produção, estoque de filamentos), pedido
  do responsável. Teste novo: `ImpressaoRecursosTests`. Evidência: CI na branch `feat/recursos-3d`.

## 5. Ritual obrigatório para todo agente em cada tarefa

### Antes de editar
- [ ] Ler este `AGENTS.md` inteiro.
- [ ] Identificar a fase e o item correspondente.
- [ ] Conferir se já está concluído; se estiver, não reimplementar.
- [ ] Inspecionar o código e testes atuais para localizar o ponto correto da alteração.
- [ ] Definir critérios de aceite e testes antes de codificar.

### Depois de editar
- [ ] Executar testes específicos e, quando possível, a suíte completa.
- [ ] Revisar diff para detectar alterações não relacionadas.
- [ ] Atualizar este plano: status, histórico, evidências e arquivos afetados.
- [ ] Atualizar documentação técnica relacionada.
- [ ] Confirmar que `AGENTS.md` foi preservado.

### Regra de encerramento da tarefa
A resposta final do agente deve informar: o que foi feito, quais itens do plano mudaram de
status, quais testes foram executados e quais limitações permanecem. Se não houve validação,
deve dizer explicitamente que a etapa está implementada, mas ainda não concluída.


