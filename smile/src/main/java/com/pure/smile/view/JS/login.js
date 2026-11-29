// TRILHA DE PACIENTES — login no navegador; a verificação real é feita pelo Spring Security.
// querySelector/getElementById encontram elementos; textContent escreve texto sem interpretar HTML.
document.querySelector('.login-card_sub').textContent = 'Entre com o email e a senha do seu cadastro.';
// autocomplete informa ao navegador a finalidade de cada campo do formulário.
document.getElementById('email').autocomplete = 'username';
document.getElementById('senha').autocomplete = 'current-password';
document.getElementById('toggleSenha').addEventListener('click', () => {
    // A função de clique alterna só a visibilidade do campo, sem alterar seu conteúdo.
    const input = document.getElementById('senha'); input.type = input.type === 'password' ? 'text' : 'password';
});
const erroLogin = document.createElement('p'); erroLogin.setAttribute('role', 'alert');
// Cria um local de erro anunciado por leitores de tela e o inclui no formulário.
document.getElementById('formLogin').append(erroLogin);
document.getElementById('formLogin').addEventListener('submit', async event => {
    // Evita o envio HTML tradicional; a função async envia a requisição usando PSApi.
    event.preventDefault();
    const button = document.getElementById('btnEntrar'); button.disabled = true; erroLogin.textContent = '';
    // Desabilitar o botão enquanto aguarda reduz envios duplicados.
    try {
        await PSApi.csrf();
        // URLSearchParams codifica os nomes email/senha esperados por ApiSecurityConfig.
        await PSApi.request('/api/auth/login', {method:'POST', body:new URLSearchParams({email:document.getElementById('email').value, senha:document.getElementById('senha').value})});
        PSApi.token = null;
        // Após autenticar, o token anterior é descartado; a próxima escrita buscará um novo token.
        location.replace('/HTML/dashboard.html');
    } catch (e) { erroLogin.textContent = e.message; }
    // catch apresenta a falha; finally reabilita o botão tanto no sucesso quanto no erro.
    finally { button.disabled = false; }
});
