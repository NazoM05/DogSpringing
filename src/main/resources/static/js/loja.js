// =====================================================================
// loja.js: páginas trazidas do ELS (berzerk, detalhes, login) no DogPrinting
//   1. Sidebar     2. Barra de anúncios     3. Carrinho lateral (localStorage)
//   4. Detalhes: galeria por cor, escolha da cor, zoom e botões de compra
// Carregado com "defer" pelo fragmento head (templates/fragments/loja.html).
// =====================================================================
(() => {
    'use strict';

    const formatarBRL = (valor) =>
        Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

    // ===== 1. Sidebar =====
    const menuBtn = document.getElementById('menuBtn');
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('overlay');

    function fecharSidebar() {
        sidebar?.classList.remove('active');
        overlay?.classList.remove('active');
    }
    menuBtn?.addEventListener('click', () => {
        carrinho.fechar();
        sidebar?.classList.toggle('active');
        overlay?.classList.toggle('active');
    });
    overlay?.addEventListener('click', fecharSidebar);

    // ===== 2. Barra de anúncios: troca a mensagem a cada 4 segundos =====
    (() => {
        const barra = document.querySelector('.barra-anuncios');
        const mensagens = barra ? barra.querySelectorAll('.anuncio') : [];
        if (mensagens.length < 2) return;
        let atual = 0;
        let timer = null;
        mensagens.forEach((m, i) => m.setAttribute('aria-hidden', i === 0 ? 'false' : 'true'));
        const proxima = () => {
            mensagens[atual].classList.remove('ativo');
            mensagens[atual].setAttribute('aria-hidden', 'true');
            atual = (atual + 1) % mensagens.length;
            mensagens[atual].classList.add('ativo');
            mensagens[atual].setAttribute('aria-hidden', 'false');
        };
        const iniciar = () => { timer = setInterval(proxima, 4000); };
        barra.addEventListener('mouseenter', () => clearInterval(timer));
        barra.addEventListener('mouseleave', iniciar);
        iniciar();
    })();

    // ===== 3. Carrinho lateral =====
    const carrinho = (() => {
        const STORAGE_KEY = 'dogprinting_carrinho_v1';
        const MAX_QTD_ITEM = 50;
        // Só imagens do próprio site (ex.: /CasePreta.png) chegam à tela
        const IMAGEM_PERMITIDA = /^\/[\w\-./]*\.png$/i;

        const drawer = document.getElementById('carrinhoDrawer');
        const backdrop = document.getElementById('carrinhoBackdrop');
        const listaEl = document.getElementById('carrinhoItens');
        const subtotalEl = document.getElementById('carrinhoSubtotal');
        const qtdTotalEl = document.getElementById('carrinhoQtdTotal');
        const btnFinalizar = document.getElementById('btnFinalizarCompra');
        const toast = document.getElementById('carrinhoToast');
        let toastTimer = null;

        // O localStorage pode ser editado pelo usuário: nada dele é confiável
        function normalizar(bruto) {
            if (!bruto || typeof bruto !== 'object') return null;
            const id = String(bruto.id ?? '').trim();
            const preco = Number(bruto.preco);
            const quantidade = Math.floor(Number(bruto.quantidade));
            if (!/^\d{1,18}$/.test(id)) return null;
            if (!Number.isFinite(preco) || preco < 0) return null;
            if (!Number.isFinite(quantidade) || quantidade < 1) return null;
            const cor = String(bruto.cor ?? 'Preto').trim().slice(0, 20) || 'Preto';
            return {
                chave: id + '__' + cor,
                id,
                nome: String(bruto.nome ?? '').slice(0, 200),
                preco,
                cor,
                imagem: IMAGEM_PERMITIDA.test(String(bruto.imagem || '')) ? String(bruto.imagem) : '',
                quantidade: Math.min(quantidade, MAX_QTD_ITEM),
            };
        }

        function ler() {
            try {
                const parsed = JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]');
                return Array.isArray(parsed) ? parsed.map(normalizar).filter(Boolean) : [];
            } catch {
                return [];
            }
        }

        function salvar(itens) {
            try { localStorage.setItem(STORAGE_KEY, JSON.stringify(itens)); } catch { /* navegador sem storage */ }
            renderizar();
        }

        function abrir() {
            if (!drawer) return;
            fecharSidebar();
            drawer.classList.add('is-open');
            backdrop?.classList.add('is-open');
            drawer.setAttribute('aria-hidden', 'false');
            document.body.classList.add('el-cart-aberto');
        }

        function fechar() {
            if (!drawer) return;
            drawer.classList.remove('is-open');
            backdrop?.classList.remove('is-open');
            drawer.setAttribute('aria-hidden', 'true');
            document.body.classList.remove('el-cart-aberto');
        }

        function mostrarToast(texto) {
            if (!toast) return;
            toast.textContent = texto;
            toast.hidden = false;
            toast.classList.remove('visivel');
            void toast.offsetWidth;
            toast.classList.add('visivel');
            clearTimeout(toastTimer);
            toastTimer = setTimeout(() => {
                toast.classList.remove('visivel');
                toast.hidden = true;
            }, 2200);
        }

        function adicionar(produto, quantidade) {
            const novo = normalizar({ ...produto, quantidade });
            if (!novo) return;
            const itens = ler();
            const existente = itens.find((i) => i.chave === novo.chave);
            if (existente) {
                existente.quantidade = Math.min(existente.quantidade + novo.quantidade, MAX_QTD_ITEM);
            } else {
                itens.push(novo);
            }
            salvar(itens);
            mostrarToast('Produto adicionado');
            if (qtdTotalEl) {
                qtdTotalEl.classList.add('pulse');
                setTimeout(() => qtdTotalEl.classList.remove('pulse'), 300);
            }
        }

        function renderizar() {
            const itens = ler();
            const qtdTotal = itens.reduce((acc, i) => acc + i.quantidade, 0);
            const subtotal = itens.reduce((acc, i) => acc + i.preco * i.quantidade, 0);

            if (qtdTotalEl) {
                qtdTotalEl.textContent = String(qtdTotal);
                qtdTotalEl.classList.toggle('is-visible', qtdTotal > 0);
            }
            if (subtotalEl) subtotalEl.textContent = formatarBRL(subtotal);
            if (btnFinalizar) btnFinalizar.hidden = itens.length === 0;
            if (!listaEl) return;

            listaEl.replaceChildren();
            if (itens.length === 0) {
                const vazio = document.createElement('p');
                vazio.className = 'el-cart-empty';
                vazio.textContent = 'Seu carrinho está vazio.';
                listaEl.appendChild(vazio);
                return;
            }

            // Montado com createElement/textContent: nada do storage é interpretado como HTML
            const criar = (tag, classe, texto) => {
                const el = document.createElement(tag);
                if (classe) el.className = classe;
                if (texto !== undefined) el.textContent = texto;
                return el;
            };

            itens.forEach((item) => {
                const linha = criar('div', 'el-cart-item');
                linha.dataset.chave = item.chave;

                if (item.imagem) {
                    const img = document.createElement('img');
                    img.src = item.imagem;
                    img.alt = item.nome;
                    linha.appendChild(img);
                } else {
                    linha.appendChild(criar('div', 'el-cart-thumb-vazio'));
                }

                const info = criar('div', 'el-cart-item-info');
                info.appendChild(criar('h4', '', item.nome));
                const meta = criar('div', 'el-cart-item-meta', 'Cor: ');
                meta.appendChild(criar('strong', '', item.cor));
                meta.appendChild(document.createTextNode(' · Unit.: ' + formatarBRL(item.preco)));
                info.appendChild(meta);
                info.appendChild(criar('div', 'el-cart-item-price', formatarBRL(item.preco * item.quantidade)));
                linha.appendChild(info);

                const controles = criar('div', 'el-cart-item-controls');
                const caixa = criar('div', 'el-cart-qty-box');
                const menos = criar('button', 'js-qty-menos', '-');
                menos.type = 'button';
                menos.setAttribute('aria-label', 'Diminuir quantidade');
                const mais = criar('button', 'js-qty-mais', '+');
                mais.type = 'button';
                mais.setAttribute('aria-label', 'Aumentar quantidade');
                caixa.append(menos, criar('span', '', String(item.quantidade)), mais);
                const remover = criar('button', 'el-cart-remove js-remover-item', 'Remover');
                remover.type = 'button';
                controles.append(caixa, remover);
                linha.appendChild(controles);

                listaEl.appendChild(linha);
            });
        }

        listaEl?.addEventListener('click', (e) => {
            const linha = e.target.closest('.el-cart-item');
            if (!linha) return;
            const itens = ler();
            const item = itens.find((i) => i.chave === linha.dataset.chave);
            if (!item) return;

            if (e.target.closest('.js-qty-mais')) {
                item.quantidade = Math.min(item.quantidade + 1, MAX_QTD_ITEM);
            } else if (e.target.closest('.js-qty-menos')) {
                item.quantidade -= 1;
            } else if (e.target.closest('.js-remover-item')) {
                item.quantidade = 0;
            } else {
                return;
            }
            salvar(itens.filter((i) => i.quantidade > 0));
        });

        document.getElementById('btnAbrirCarrinho')?.addEventListener('click', abrir);
        document.getElementById('btnFecharCarrinho')?.addEventListener('click', fechar);
        backdrop?.addEventListener('click', fechar);
        document.getElementById('btnLimparCarrinho')?.addEventListener('click', () => salvar([]));
        // O pagamento ainda está no modal do DogPrinting.html (página "/"): por enquanto só avisa
        btnFinalizar?.addEventListener('click', () => mostrarToast('Pagamento em breve nesta página'));
        document.addEventListener('keydown', (e) => { if (e.key === 'Escape') fechar(); });
        window.addEventListener('storage', (e) => { if (e.key === STORAGE_KEY) renderizar(); });

        renderizar();
        return { abrir, fechar, adicionar };
    })();

    // ===== 4. Detalhes do produto =====
    (() => {
        const box = document.querySelector('.detalhes-box');
        if (!box) return;

        const principal = document.getElementById('imagemPrincipal');
        const legenda = document.getElementById('legendaImagem');
        const tagCor = document.getElementById('tagCor');
        const corEscolhida = document.getElementById('corEscolhida');
        const minis = Array.from(box.querySelectorAll('.detalhes-mini'));
        const botoesCor = Array.from(box.querySelectorAll('.detalhes-tamanhos button[data-cor]'));
        let indiceAtual = 0;

        // Trocar a cor muda a foto principal, a legenda, a amostra e o que vai para o carrinho
        function selecionarCor(indice) {
            const mini = minis[indice];
            if (!mini) return;
            indiceAtual = indice;
            const { src, rotulo, hex } = mini.dataset;

            minis.forEach((m, i) => {
                m.classList.toggle('ativa', i === indice);
                m.setAttribute('aria-pressed', i === indice ? 'true' : 'false');
            });
            botoesCor.forEach((b) => {
                const ativo = b.dataset.cor === rotulo;
                b.classList.toggle('ativo', ativo);
                b.setAttribute('aria-checked', ativo ? 'true' : 'false');
            });

            if (principal) {
                principal.classList.add('trocando');
                setTimeout(() => {
                    principal.src = src;
                    principal.alt = (principal.dataset.nome || '') + ' - ' + rotulo;
                    principal.classList.remove('trocando');
                }, 120);
            }
            if (legenda) legenda.textContent = rotulo;
            if (tagCor) tagCor.textContent = rotulo;
            if (corEscolhida) corEscolhida.textContent = rotulo;
            box.style.setProperty('--cor-produto', hex);
            box.dataset.produtoCor = rotulo;
            box.dataset.produtoImagem = src;
        }

        minis.forEach((m, i) => m.addEventListener('click', () => selecionarCor(i)));
        botoesCor.forEach((b) => b.addEventListener('click', () => {
            const i = minis.findIndex((m) => m.dataset.rotulo === b.dataset.cor);
            if (i >= 0) selecionarCor(i);
        }));

        // Comprar agora / Adicionar ao carrinho
        box.querySelectorAll('.js-add-carrinho').forEach((btn) => btn.addEventListener('click', () => {
            const qtd = parseInt(document.getElementById('quantidade')?.value, 10) || 1;
            carrinho.adicionar({
                id: box.dataset.produtoId,
                nome: box.dataset.produtoNome,
                preco: box.dataset.produtoPreco,
                imagem: box.dataset.produtoImagem,
                cor: box.dataset.produtoCor,
            }, qtd);
            if (btn.hasAttribute('data-abrir-carrinho')) carrinho.abrir();
        }));

        // Zoom: percorre as cores com as setas
        const modal = document.getElementById('zoomModal');
        const zImg = document.getElementById('zoomImg');
        const zLeg = document.getElementById('zoomLegenda');
        if (!modal || !zImg) return;

        function mostrarNoZoom(indice) {
            const mini = minis[indice];
            if (!mini) return;
            zImg.src = mini.dataset.src;
            zImg.alt = (principal?.dataset.nome || '') + ' - ' + mini.dataset.rotulo;
            if (zLeg) zLeg.textContent = mini.dataset.rotulo;
        }
        function abrirZoom() {
            mostrarNoZoom(indiceAtual);
            modal.hidden = false;
            document.body.classList.add('zoom-aberto');
            document.getElementById('zoomFechar')?.focus();
        }
        function fecharZoom() {
            modal.hidden = true;
            document.body.classList.remove('zoom-aberto');
        }
        const passo = (d) => {
            selecionarCor((indiceAtual + d + minis.length) % minis.length);
            mostrarNoZoom(indiceAtual);
        };

        document.getElementById('btnAmpliar')?.addEventListener('click', abrirZoom);
        principal?.addEventListener('click', abrirZoom);
        document.getElementById('zoomFechar')?.addEventListener('click', fecharZoom);
        document.getElementById('zoomAnt')?.addEventListener('click', () => passo(-1));
        document.getElementById('zoomProx')?.addEventListener('click', () => passo(1));
        modal.addEventListener('click', (e) => { if (e.target === modal) fecharZoom(); });
        document.addEventListener('keydown', (e) => {
            if (modal.hidden) return;
            if (e.key === 'Escape') fecharZoom();
            if (e.key === 'ArrowLeft') passo(-1);
            if (e.key === 'ArrowRight') passo(1);
        });
    })();
})();
