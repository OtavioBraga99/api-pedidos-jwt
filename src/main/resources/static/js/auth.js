const abaLogin = document.getElementById('aba-login');
const abaRegistro = document.getElementById('aba-registro');
const formLogin = document.getElementById('form-login');
const formRegistro = document.getElementById('form-registro');
const mensagem = document.getElementById('mensagem');

function mostrarMensagem(texto, tipo) {
    mensagem.textContent = texto;
    mensagem.className = tipo;
}

abaLogin.addEventListener('click', () => {
    abaLogin.classList.add('ativa');
    abaRegistro.classList.remove('ativa');
    formLogin.classList.remove('oculto');
    formRegistro.classList.add('oculto');
    mostrarMensagem('', '');
});

abaRegistro.addEventListener('click', () => {
    abaRegistro.classList.add('ativa');
    abaLogin.classList.remove('ativa');
    formRegistro.classList.remove('oculto');
    formLogin.classList.add('oculto');
    mostrarMensagem('', '');
});

async function fazerLogin(login, senha) {
    const resposta = await fetch('/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ login, senha })
    });

    if (resposta.ok) {
        const dados = await resposta.json();
        localStorage.setItem('token', dados.token);
        return true;
    }
    return false;
}

formLogin.addEventListener('submit', async (evento) => {
    evento.preventDefault();

    const sucesso = await fazerLogin(
        document.getElementById('login-usuario').value,
        document.getElementById('login-senha').value
    );

    if (sucesso) {
        window.location.href = 'produtos.html';
    } else {
        mostrarMensagem('Login ou senha inválidos.', 'erro');
    }
});

formRegistro.addEventListener('submit', async (evento) => {
    evento.preventDefault();

    const login = document.getElementById('registro-login').value;
    const senha = document.getElementById('registro-senha').value;

    const resposta = await fetch('/auth/registrar', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            nome: document.getElementById('registro-nome').value,
            idade: Number(document.getElementById('registro-idade').value),
            login: login,
            senha: senha
        })
    });

    if (resposta.ok) {
        const sucesso = await fazerLogin(login, senha);
        if (sucesso) {
            window.location.href = 'produtos.html';
        }
    } else {
        mostrarMensagem('Erro ao registrar. Login já existe?', 'erro');
    }
});