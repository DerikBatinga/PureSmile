/* Sessão e chamadas à API. Senhas e credenciais não são armazenadas no navegador. */
// TRILHA DE PACIENTES — cliente HTTP compartilhado: app.js chama estes métodos para acessar Java.
// window torna PSApi acessível aos outros scripts; async permite usar await para esperar respostas.
window.PSApi = {
    // Estado em memória: token CSRF e perfil. O cookie de sessão é administrado pelo navegador.
    token: null,
    usuario: null,
    async csrf() {
        // fetch faz a requisição; same-origin inclui cookies quando a URL é da mesma origem.
        const r = await fetch('/api/auth/csrf', { credentials: 'same-origin' });
        if (!r.ok) throw new Error('Não foi possível iniciar a sessão.');
        this.token = await r.json();
        // json() lê o corpo: {token, headerName}, fornecido pelo ContaController.
    },
    async request(path, options = {}) {
        // options={} é o valor padrão; || usa GET quando nenhum método é informado.
        const method = options.method || 'GET';
        if (method !== 'GET' && !this.token) await this.csrf();
        // Copia cabeçalhos com spread (...); nas escritas acrescenta o token exigido pelo Spring.
        const headers = { ...options.headers };
        if (method !== 'GET') headers[this.token.headerName] = this.token.token;
        let body = options.body;
        // Objetos comuns viram JSON. URLSearchParams mantém o formato de formulário usado no login.
        if (body && !(body instanceof URLSearchParams)) {
            headers['Content-Type'] = 'application/json'; body = JSON.stringify(body);
        }
        const r = await fetch(path, { ...options, method, headers, body, credentials: 'same-origin' });
        // fetch não lança erro só porque recebeu 400/403/500: precisamos verificar r.ok.
        if (!r.ok) {
            const text = await r.text();
            let message;
            try { const e = JSON.parse(text); message = e.mensagem || e.message; } catch (_) { message = text; }
            // Tenta ler mensagem JSON; se vier texto simples, usa-o. 401 pede novo login.
            if (r.status === 401 && !location.pathname.endsWith('login.html')) location.replace('/HTML/login.html');
            throw new Error(message && !message.startsWith('<') ? message : ({401:'Entre novamente para continuar.',403:'Você não tem permissão para esta operação ou sua sessão expirou.',409:'Os dados conflitam com um registro existente.'}[r.status] || 'Não foi possível concluir a operação.'));
        }
        return r.status === 204 ? null : (r.headers.get('content-type') || '').includes('json') ? r.json() : null;
        // 204 não tem corpo; nos demais casos, só interpreta como JSON se o cabeçalho indicar JSON.
    },
    session() {
        // Guarda a Promise em ready para compartilhar a mesma consulta de sessão entre os scripts.
        // O papel vem de /me, validado no servidor; não é escolhido pelo localStorage.
        if (!this.ready) this.ready = this.request('/api/auth/me').then(async user => {
            this.usuario = user;
            this.preferencias = await this.request('/api/auth/preferencias');
            // O localStorage guarda apenas a preferência visual e remove o antigo papel local.
            document.documentElement.dataset.theme = this.preferencias.tema;
            localStorage.setItem('ps-tema', this.preferencias.tema);
            localStorage.removeItem('ps-role');
            return user;
        }).catch(error => { this.ready = null; throw error; });
        return this.ready;
    },
    async logout() {
        // POST invalida a sessão no servidor; replace leva ao login sem manter esta página no histórico.
        await this.request('/api/auth/logout', {method:'POST'});
        localStorage.removeItem('ps-role'); location.replace('/HTML/login.html');
    }
};
