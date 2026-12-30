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
    document.getElementById('titulo-pagina').textContent = 'Todos os pedidos';
    document.title = 'Todos os pedidos';
}

// Próximo status permitido, espelhando a regra do backend
const PROXIMO_STATUS = {
    CRIADO: 'PAGO',
    PAGO: 'ENVIADO',
    ENVIADO: 'ENTREGUE'
};

function formatarPreco(valor) {
    return 'R$ ' + Number(valor).toFixed(2).replace('.', ',');
}

function formatarData(dataIso) {
    if (!dataIso) return '';
    const data = new Date(dataIso);
    return data.toLocaleDateString('pt-BR') + ' às '
        + data.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
}

let pedidos = [];

function renderizarPedidos() {
    const lista = document.getElementById('lista-pedidos');
    lista.innerHTML = '';

    if (pedidos.length === 0) {
        lista.innerHTML = ehAdmin
            ? '<p>Nenhum pedido foi feito ainda.</p>'
            : '<p>Você ainda não fez nenhum pedido.</p>';
        return;
    }

    pedidos.forEach(pedido => {
        const div = document.createElement('div');
        div.className = 'pedido';

        const podeCancelar = !ehAdmin && pedido.status === 'CRIADO';
        const proximoStatus = ehAdmin ? PROXIMO_STATUS[pedido.status] : null;

        const itensHtml = (pedido.itens || []).map(item => {
            const imagem = item.imagemUrl
                || `https://placehold.co/400x300/e0e7ff/2563eb?text=${encodeURIComponent(item.nomeProduto)}`;

            return `
                <div class="pedido-item">
                    <img src="${imagem}" alt="${item.nomeProduto}" onerror="this.onerror=null; this.src='https://placehold.co/400x300/e0e7ff/2563eb?text=Sem+imagem'">
                    <div class="pedido-item-info">
                        <p><strong>${item.nomeProduto}</strong></p>
                        <p>${item.quantidade} x ${formatarPreco(item.precoUnitario)}</p>
                    </div>
                    <strong>${formatarPreco(item.subtotal)}</strong>
                </div>
            `;
        }).join('');

        div.innerHTML = `
            <div class="pedido-cabecalho">
                <div class="pedido-info">
                    <h3>Pedido #${pedido.id}</h3>
                    ${ehAdmin && pedido.clienteNome ? `<p>Cliente: <strong>${pedido.clienteNome}</strong></p>` : ''}
                    <p>${formatarData(pedido.dataPedido)}</p>
                    <p>Status: <strong>${pedido.status}</strong></p>
                </div>
                <div class="pedido-acoes">
                    ${proximoStatus
            ? `<button class="btn-avancar-status" data-id="${pedido.id}" data-status="${proximoStatus}">Marcar como ${proximoStatus}</button>`
            : ''}
                    ${podeCancelar
            ? `<button class="btn-cancelar" data-id="${pedido.id}">Cancelar pedido</button>`
            : ''}
                </div>
            </div>
            <div class="pedido-itens">${itensHtml}</div>
            <p class="pedido-total">Total: <strong>${formatarPreco(pedido.total)}</strong></p>
        `;

        lista.appendChild(div);
    });
}

async function carregarPedidos() {
    const lista = document.getElementById('lista-pedidos');
    lista.innerHTML = '<p>Carregando pedidos...</p>';

    try {
        const resposta = await fetch(ehAdmin ? '/pedidos/todos' : '/pedidos', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (resposta.status === 401 || resposta.status === 403) {
            localStorage.removeItem('token');
            window.location.href = 'index.html';
            return;
        }

        if (!resposta.ok) {
            throw new Error('Erro ao carregar pedidos: ' + resposta.status);
        }

        pedidos = await resposta.json();
        pedidos.sort((a, b) => b.id - a.id);
        renderizarPedidos();
    } catch (erro) {
        console.error(erro);
        lista.innerHTML = '<p>Não foi possível carregar os pedidos. Tente recarregar a página.</p>';
    }
}

document.getElementById('lista-pedidos').addEventListener('click', async (evento) => {
    const botaoCancelar = evento.target.closest('.btn-cancelar');
    if (botaoCancelar) {
        await cancelarPedido(botaoCancelar);
        return;
    }

    const botaoAvancar = evento.target.closest('.btn-avancar-status');
    if (botaoAvancar) {
        await avancarStatus(botaoAvancar);
    }
});

async function cancelarPedido(botao) {
    const id = botao.dataset.id;
    if (!confirm('Tem certeza que deseja cancelar o pedido #' + id + '?')) return;

    botao.disabled = true;
    botao.textContent = 'Cancelando...';

    try {
        const resposta = await fetch('/pedidos/' + id + '/cancelar', {
            method: 'PATCH',
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (!resposta.ok) {
            const erro = await resposta.json().catch(() => null);
            throw new Error(erro?.mensagem || 'Erro ao cancelar: ' + resposta.status);
        }

        const atualizado = await resposta.json();
        const indice = pedidos.findIndex(p => p.id === atualizado.id);
        if (indice >= 0) pedidos[indice] = atualizado;
        renderizarPedidos();
    } catch (erro) {
        console.error(erro);
        alert(erro.message);
        botao.disabled = false;
        botao.textContent = 'Cancelar pedido';
    }
}

async function avancarStatus(botao) {
    const id = botao.dataset.id;
    const novoStatus = botao.dataset.status;

    botao.disabled = true;
    botao.textContent = 'Atualizando...';

    try {
        const resposta = await fetch('/pedidos/' + id + '/status', {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + token
            },
            body: JSON.stringify({ status: novoStatus })
        });

        if (!resposta.ok) {
            const erro = await resposta.json().catch(() => null);
            throw new Error(erro?.mensagem || 'Erro ao atualizar status: ' + resposta.status);
        }

        const atualizado = await resposta.json();
        const indice = pedidos.findIndex(p => p.id === atualizado.id);
        if (indice >= 0) pedidos[indice] = atualizado;
        renderizarPedidos();
    } catch (erro) {
        console.error(erro);
        alert(erro.message);
        botao.disabled = false;
        botao.textContent = 'Marcar como ' + novoStatus;
    }
}

carregarPedidos();