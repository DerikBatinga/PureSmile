document.querySelector('.login-card_sub').textContent = 'Entre com o email e a senha do seu cadastro.';
document.getElementById('email').autocomplete = 'username';
document.getElementById('senha').autocomplete = 'current-password';
document.getElementById('toggleSenha').addEventListener('click', () => {
    const input = document.getElementById('senha'); input.type = input.type === 'password' ? 'text' : 'password';
});
const erroLogin = document.createElement('p'); erroLogin.setAttribute('role', 'alert');
document.getElementById('formLogin').append(erroLogin);
document.getElementById('formLogin').addEventListener('submit', async event => {
    event.preventDefault();
    const button = document.getElementById('btnEntrar'); button.disabled = true; erroLogin.textContent = '';
    try {
        await PSApi.csrf();
        await PSApi.request('/api/auth/login', {method:'POST', body:new URLSearchParams({email:document.getElementById('email').value, senha:document.getElementById('senha').value})});
        PSApi.token = null;
        location.replace('/HTML/dashboard.html');
    } catch (e) { erroLogin.textContent = e.message; }
    finally { button.disabled = false; }
});
