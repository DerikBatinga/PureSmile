/* Sessão e chamadas à API. Senhas e credenciais não são armazenadas no navegador. */
window.PSApi = {
    token: null,
    usuario: null,
    async csrf() {
        const r = await fetch('/api/auth/csrf', { credentials: 'same-origin' });
        if (!r.ok) throw new Error('Não foi possível iniciar a sessão.');
        this.token = await r.json();
    },
    async request(path, options = {}) {
        const method = options.method || 'GET';
        if (method !== 'GET' && !this.token) await this.csrf();
        const headers = { ...options.headers };
        if (method !== 'GET') headers[this.token.headerName] = this.token.token;
        let body = options.body;
        if (body && !(body instanceof URLSearchParams)) {
            headers['Content-Type'] = 'application/json'; body = JSON.stringify(body);
        }
        const r = await fetch(path, { ...options, method, headers, body, credentials: 'same-origin' });
        if (!r.ok) {
            const text = await r.text();
            let message;
            try { const e = JSON.parse(text); message = e.mensagem || e.message; } catch (_) { message = text; }
            if (r.status === 401 && !location.pathname.endsWith('login.html')) location.replace('/HTML/login.html');
            throw new Error(message && !message.startsWith('<') ? message : ({401:'Entre novamente para continuar.',403:'Você não tem permissão para esta operação ou sua sessão expirou.',409:'Os dados conflitam com um registro existente.'}[r.status] || 'Não foi possível concluir a operação.'));
        }
        return r.status === 204 ? null : (r.headers.get('content-type') || '').includes('json') ? r.json() : null;
    },
    session() {
        if (!this.ready) this.ready = this.request('/api/auth/me').then(async user => {
            this.usuario = user;
            this.preferencias = await this.request('/api/auth/preferencias');
            document.documentElement.dataset.theme = this.preferencias.tema;
            localStorage.setItem('ps-tema', this.preferencias.tema);
            localStorage.removeItem('ps-role');
            return user;
        }).catch(error => { this.ready = null; throw error; });
        return this.ready;
    },
    async logout() {
        await this.request('/api/auth/logout', {method:'POST'});
        localStorage.removeItem('ps-role'); location.replace('/HTML/login.html');
    }
};
