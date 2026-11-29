// TRILHA DE PACIENTES — monta a moldura comum: menu lateral, cabeçalho, tema e botão de saída.
// Ocultar um item melhora a interface; a proteção real das operações continua sendo no backend.
const PSLayout = {
    titles: {dashboard:'Visão geral',agenda:'Agenda',pacientes:'Pacientes',procedimentos:'Tratamentos e procedimentos',pagamentos:'Financeiro',configuracoes:'Gestão da clínica',perfil:'Meu perfil','paciente-detalhes':'Histórico do paciente'},
    title(page) { return this.titles[page]||'Pure Smile'; },
    async render() {
        // Espera o perfil confirmado pelo servidor e calcula quais itens de menu serão exibidos.
        const u=await PSApi.session(),admin=u.role==='ADMINISTRADOR',staff=u.role!=='PACIENTE';
        const roles={ADMINISTRADOR:'Administração',DENTISTA:'Dentista',PACIENTE:'Paciente'};
        const nav=[['dashboard','ri-layout-grid-line','Visão geral'],['agenda','ri-calendar-2-line',staff?'Agenda':'Minhas consultas'],
            ...(staff?[['pacientes','ri-group-line','Pacientes']]:[]),['procedimentos','ri-tooth-line',staff?'Tratamentos':'Meus tratamentos'],
            ...(u.role!=='DENTISTA'?[['pagamentos','ri-wallet-3-line',admin?'Financeiro':'Meus pagamentos']]:[]),
            ...(admin?[['configuracoes','ri-settings-3-line','Gestão da clínica']]:[]),['perfil','ri-user-3-line','Meu perfil']];
        const page=location.pathname.split('/').pop().replace('.html','');
        // Extrai o nome da página da URL. escaparHtml protege texto inserido nos templates HTML.
        const esc=value=>AJUDA.escaparHtml(value||'');
        const initials=u.nomeCompleto.split(' ').filter(Boolean).slice(0,2).map(n=>n[0]).join('');
        // split separa nomes; filter remove vazios; slice pega dois; map obtém iniciais; join junta.
        document.getElementById('ps-sidebar').innerHTML=`<a class="sidebar__brand" href="dashboard.html" aria-label="Pure Smile, início"><span class="sidebar__mark"><i class="ri-tooth-line" aria-hidden="true"></i></span><span class="sidebar__brand-text"><strong>pure<span>smile</span></strong><small>Cuidado em cada detalhe</small></span></a><div class="sidebar__section-label">${staff?'ESPAÇO DA CLÍNICA':'SEU ESPAÇO'}</div><nav class="sidebar__nav" aria-label="Seções do sistema">${nav.map(([href,icon,label])=>`<a class="nav-item ${page===href?'is-active':''}" ${page===href?'aria-current="page"':''} href="${href}.html"><i class="${icon}" aria-hidden="true"></i><span>${label}</span></a>`).join('')}</nav><div class="sidebar__footer"><div class="sidebar__identity"><span class="ps-avatar" aria-hidden="true">${esc(initials)}</span><div><strong>${esc(u.nomeCompleto)}</strong><small>${roles[u.role]}</small></div></div><button class="sidebar__logout" id="sair"><i class="ri-logout-box-r-line" aria-hidden="true"></i>Sair da conta</button></div>`;
        document.getElementById('ps-topbar').innerHTML=`<div class="topbar__heading"><span class="topbar__eyebrow">PURE SMILE / ${staff?'CLÍNICA':'PACIENTE'}</span><h1 class="topbar__title">${esc(this.title(page))}</h1></div><div class="topbar__actions"><span class="ps-session-label"><span></span>${roles[u.role]}</span><button class="icon-btn" id="tema" aria-label="Alternar tema" title="Alternar tema"><i class="${document.documentElement.dataset.theme==='dark'?'ri-sun-line':'ri-moon-line'}" aria-hidden="true"></i></button><a class="ps-avatar" href="perfil.html" aria-label="Meu perfil">${esc(initials)}</a></div>`;
        document.getElementById('sair').addEventListener('click',()=>PSApi.logout().catch(e=>PSApp.message(e.message,true)));
        document.getElementById('tema').addEventListener('click',async()=>{
            try{
                const tema=document.documentElement.dataset.theme==='dark'?'light':'dark';
                PSApi.preferencias=await PSApi.request('/api/auth/preferencias',{method:'PUT',body:{...PSApi.preferencias,tema}});
                document.documentElement.dataset.theme=tema;localStorage.setItem('ps-tema',tema);
                document.querySelector('#tema i').className=tema==='dark'?'ri-sun-line':'ri-moon-line';
            }catch(e){PSApp.message(e.message,true);}
        });
    }
};
// Só usa os elementos depois que o navegador terminou de construir o DOM do HTML.
document.addEventListener('DOMContentLoaded',()=>PSLayout.render().catch(()=>{}));
