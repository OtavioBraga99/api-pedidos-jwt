const token = localStorage.getItem('token');

if (!token) {
    window.location.href = 'index.html';
}

document.getElementById('btn-sair').addEventListener('click', () => {
    localStorage.removeItem('token');
    window.location.href = 'index.html';
});

// ---------- Admin: leitura da role do token ----------
function lerRoleDoToken() {
    try {
        const payload = token.split('.')[1];
        const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
        return JSON.parse(json).role;
    } catch {
        return null;
    }
}

const ehAdmin = lerRoleDoToken() === 'ADMIN';

if (ehAdmin) {
    document.getElementById('btn-novo-produto').classList.remove('oculto');
}

// ---------- Produtos ----------
const ITENS_POR_PAGINA = 12;
let produtos = [];
let paginaAtual = 1;
let termoBusca = '';

function produtosFiltrados() {
    const termo = termoBusca.trim().toLowerCase();
    if (!termo) return produtos;
    return produtos.filter(p => p.nome.toLowerCase().includes(termo));
}

function formatarPreco(valor) {
    return 'R$ ' + valor.toFixed(2).replace('.', ',');
}

function renderizarPagina() {
    const lista = document.getElementById('lista-produtos');
    lista.innerHTML = '';

    const filtrados = produtosFiltrados();
    const inicio = (paginaAtual - 1) * ITENS_POR_PAGINA;
    const produtosDaPagina = filtrados.slice(inicio, inicio + ITENS_POR_PAGINA);

    if (produtosDaPagina.length === 0) {
        lista.innerHTML = '<p>Nenhum produto encontrado.</p>';
    }

    produtosDaPagina.forEach(produto => {
        const imagem = produto.imagemUrl
            || `https://placehold.co/400x300/e0e7ff/2563eb?text=${encodeURIComponent(produto.nome)}`;

        const card = document.createElement('div');
        card.className = 'produto';
        card.innerHTML = `
            <img src="${imagem}" alt="${produto.nome}">
            <div class="produto-info">
                <h3>${produto.nome}</h3>
                <p class="preco">${formatarPreco(produto.preco)}</p>
                <button class="btn-comprar" data-id="${produto.id}">Adicionar ao carrinho</button>
                ${ehAdmin ? `
                    <div class="produto-admin-acoes">
                        <button class="btn-editar" data-acao-admin="editar" data-id="${produto.id}">Editar</button>
                        <button class="btn-excluir" data-acao-admin="excluir" data-id="${produto.id}">Excluir</button>
                    </div>
                ` : ''}
            </div>
        `;
        lista.appendChild(card);
    });

    renderizarPaginacao();
}

function renderizarPaginacao() {
    const totalPaginas = Math.ceil(produtosFiltrados().length / ITENS_POR_PAGINA);
    const paginacao = document.getElementById('paginacao');
    paginacao.innerHTML = '';

    const btnAnterior = document.createElement('button');
    btnAnterior.textContent = 'Anterior';
    btnAnterior.disabled = paginaAtual === 1;
    btnAnterior.addEventListener('click', () => {
        paginaAtual--;
        renderizarPagina();
    });
    paginacao.appendChild(btnAnterior);

    for (let i = 1; i <= totalPaginas; i++) {
        const btn = document.createElement('button');
        btn.textContent = i;
        if (i === paginaAtual) btn.classList.add('ativa');
        btn.addEventListener('click', () => {
            paginaAtual = i;
            renderizarPagina();
        });
        paginacao.appendChild(btn);
    }

    const btnProxima = document.createElement('button');
    btnProxima.textContent = 'Próxima';
    btnProxima.disabled = paginaAtual >= totalPaginas;
    btnProxima.addEventListener('click', () => {
        paginaAtual++;
        renderizarPagina();
    });
    paginacao.appendChild(btnProxima);
}

async function carregarProdutos() {
    const resposta = await fetch('/produtos', {
        headers: {
            'Authorization': 'Bearer ' + token
        }
    });

    if (!resposta.ok) {
        localStorage.removeItem('token');
        window.location.href = 'index.html';
        return;
    }

    produtos = await resposta.json();
    renderizarPagina();
}

carregarProdutos();

// ---------- Busca ----------
document.getElementById('busca-produto').addEventListener('input', (evento) => {
    termoBusca = evento.target.value;
    paginaAtual = 1;
    renderizarPagina();
});

// ---------- Carrinho ----------
let carrinho = JSON.parse(localStorage.getItem('carrinho') || '[]');

function salvarCarrinho() {
    localStorage.setItem('carrinho', JSON.stringify(carrinho));
}

function adicionarAoCarrinho(id) {
    const produto = produtos.find(p => p.id === id);
    if (!produto) return;

    const item = carrinho.find(i => i.id === id);
    const qtdAtual = item ? item.quantidade : 0;

    if (qtdAtual >= produto.quantidade) {
        alert('Estoque máximo atingido para ' + produto.nome);
        return;
    }

    if (item) {
        item.quantidade++;
    } else {
        carrinho.push({ id: produto.id, nome: produto.nome, preco: produto.preco, quantidade: 1 });
    }

    salvarCarrinho();
    renderizarCarrinho();
}

function renderizarCarrinho() {
    const container = document.getElementById('carrinho-itens');
    container.innerHTML = '';

    if (carrinho.length === 0) {
        container.innerHTML = '<p>Seu carrinho está vazio.</p>';
    }

    carrinho.forEach(item => {
        const div = document.createElement('div');
        div.className = 'carrinho-item';
        div.innerHTML = `
            <div class="carrinho-item-info">
                <p><strong>${item.nome}</strong></p>
                <p>${formatarPreco(item.preco * item.quantidade)}</p>
            </div>
            <div class="carrinho-qtd">
                <button data-acao="diminuir" data-id="${item.id}">-</button>
                <span>${item.quantidade}</span>
                <button data-acao="aumentar" data-id="${item.id}">+</button>
            </div>
            <button class="btn-remover" data-acao="remover" data-id="${item.id}">Remover</button>
        `;
        container.appendChild(div);
    });

    const totalItens = carrinho.reduce((soma, i) => soma + i.quantidade, 0);
    const totalValor = carrinho.reduce((soma, i) => soma + i.preco * i.quantidade, 0);

    document.getElementById('carrinho-contador').textContent = totalItens;
    document.getElementById('carrinho-total').textContent = formatarPreco(totalValor);
    document.getElementById('btn-finalizar').disabled = carrinho.length === 0;
}

document.getElementById('lista-produtos').addEventListener('click', (evento) => {
    const botao = evento.target.closest('.btn-comprar');
    if (botao) adicionarAoCarrinho(Number(botao.dataset.id));
});

document.getElementById('carrinho-itens').addEventListener('click', (evento) => {
    const botao = evento.target.closest('button[data-acao]');
    if (!botao) return;

    const id = Number(botao.dataset.id);
    const item = carrinho.find(i => i.id === id);
    if (!item) return;

    if (botao.dataset.acao === 'aumentar') {
        adicionarAoCarrinho(id);
        return;
    }
    if (botao.dataset.acao === 'diminuir') item.quantidade--;
    if (botao.dataset.acao === 'remover' || item.quantidade <= 0) {
        carrinho = carrinho.filter(i => i.id !== id);
    }

    salvarCarrinho();
    renderizarCarrinho();
});

function abrirCarrinho() {
    document.getElementById('carrinho-painel').classList.remove('oculto');
    document.getElementById('carrinho-fundo').classList.remove('oculto');
}

function fecharCarrinho() {
    document.getElementById('carrinho-painel').classList.add('oculto');
    document.getElementById('carrinho-fundo').classList.add('oculto');
}

document.getElementById('btn-carrinho').addEventListener('click', abrirCarrinho);
document.getElementById('btn-fechar-carrinho').addEventListener('click', fecharCarrinho);
document.getElementById('carrinho-fundo').addEventListener('click', fecharCarrinho);

renderizarCarrinho();

document.getElementById('btn-finalizar').addEventListener('click', async () => {
    const botao = document.getElementById('btn-finalizar');
    botao.disabled = true;
    botao.textContent = 'Finalizando...';

    try {
        const resposta = await fetch('/pedidos', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('token')
            },
            body: JSON.stringify({
                itens: carrinho.map(item => ({
                    produtoId: item.id,
                    quantidade: item.quantidade
                }))
            })
        });

        if (!resposta.ok) {
            const erro = await resposta.json().catch(() => null);

            if (resposta.status === 401 || resposta.status === 403) {
                alert('Sua sessão expirou, faça login novamente.');
                localStorage.removeItem('token');
                window.location.href = 'index.html';
                return;
            }

            throw new Error(erro?.mensagem || 'Erro ao finalizar: ' + resposta.status);
        }

        const pedido = await resposta.json();
        alert('Pedido ' + pedido.id + ' criado com sucesso!');

        carrinho = [];
        salvarCarrinho();
        renderizarCarrinho();
        fecharCarrinho();
        carregarProdutos();
    } catch (erro) {
        console.error(erro);
        alert(erro.message);
    } finally {
        botao.disabled = carrinho.length === 0;
        botao.textContent = 'Finalizar compra';
    }
});

// ---------- Admin: produtos ----------
let produtoEditandoId = null;

function abrirFormularioProduto(produto = null) {
    produtoEditandoId = produto ? produto.id : null;
    document.getElementById('produto-formulario-titulo').textContent =
        produto ? 'Editar produto' : 'Novo produto';
    document.getElementById('campo-nome').value = produto?.nome || '';
    document.getElementById('campo-preco').value = produto?.preco ?? '';
    document.getElementById('campo-quantidade').value = produto?.quantidade ?? '';
    document.getElementById('campo-imagem').value = produto?.imagemUrl || '';
    document.getElementById('produto-fundo').classList.remove('oculto');
    document.getElementById('produto-formulario').classList.remove('oculto');
}

function fecharFormularioProduto() {
    document.getElementById('produto-fundo').classList.add('oculto');
    document.getElementById('produto-formulario').classList.add('oculto');
}

document.getElementById('btn-novo-produto').addEventListener('click', () => abrirFormularioProduto());
document.getElementById('btn-cancelar-produto').addEventListener('click', fecharFormularioProduto);
document.getElementById('produto-fundo').addEventListener('click', fecharFormularioProduto);

document.getElementById('lista-produtos').addEventListener('click', async (evento) => {
    const botao = evento.target.closest('button[data-acao-admin]');
    if (!botao) return;

    const id = Number(botao.dataset.id);
    const produto = produtos.find(p => p.id === id);
    if (!produto) return;

    if (botao.dataset.acaoAdmin === 'editar') {
        abrirFormularioProduto(produto);
        return;
    }

    if (!confirm(`Excluir "${produto.nome}"?`)) return;

    const resposta = await fetch(`/produtos/${id}`, {
        method: 'DELETE',
        headers: { 'Authorization': 'Bearer ' + token }
    });

    if (!resposta.ok && resposta.status !== 404) {
        alert('Erro ao excluir: ' + resposta.status);
        return;
    }

    carregarProdutos();
});

document.getElementById('form-produto').addEventListener('submit', async (evento) => {
    evento.preventDefault();

    const dados = {
        nome: document.getElementById('campo-nome').value.trim(),
        preco: Number(document.getElementById('campo-preco').value),
        quantidade: Number(document.getElementById('campo-quantidade').value),
        imagemUrl: document.getElementById('campo-imagem').value.trim() || null
    };

    const editando = produtoEditandoId !== null;
    const resposta = await fetch(editando ? `/produtos/${produtoEditandoId}` : '/produtos', {
        method: editando ? 'PUT' : 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + token
        },
        body: JSON.stringify(dados)
    });

    if (!resposta.ok) {
        const erro = await resposta.json().catch(() => null);
        alert(erro?.mensagem || 'Erro ao salvar: ' + resposta.status);
        return;
    }

    fecharFormularioProduto();
    carregarProdutos();
});