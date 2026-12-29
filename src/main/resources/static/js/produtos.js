const token = localStorage.getItem('token');

if (!token) {
    window.location.href = 'index.html';
}

document.getElementById('btn-sair').addEventListener('click', () => {
    localStorage.removeItem('token');
    window.location.href = 'index.html';
});

const ITENS_POR_PAGINA = 12;
let produtos = [];
let paginaAtual = 1;

function renderizarPagina() {
    const lista = document.getElementById('lista-produtos');
    lista.innerHTML = '';

    const inicio = (paginaAtual - 1) * ITENS_POR_PAGINA;
    const produtosDaPagina = produtos.slice(inicio, inicio + ITENS_POR_PAGINA);

    produtosDaPagina.forEach(produto => {
        const imagem = produto.imagemUrl
            || `https://placehold.co/400x300/e0e7ff/2563eb?text=${encodeURIComponent(produto.nome)}`;

        const card = document.createElement('div');
        card.className = 'produto';
        card.innerHTML = `
            <img src="${imagem}" alt="${produto.nome}">
            <div class="produto-info">
                <h3>${produto.nome}</h3>
                <p class="preco">R$ ${produto.preco.toFixed(2).replace('.', ',')}</p>
                <button class="btn-comprar">Adicionar ao carrinho</button>
            </div>
        `;
        lista.appendChild(card);
    });

    renderizarPaginacao();
}

function renderizarPaginacao() {
    const totalPaginas = Math.ceil(produtos.length / ITENS_POR_PAGINA);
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
    btnProxima.disabled = paginaAtual === totalPaginas;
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