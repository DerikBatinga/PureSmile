/* Telas conectadas à API: nenhuma lista demonstrativa ou confirmação sem gravação. */
// TRILHA DE PACIENTES — leia patients -> patientFields -> act -> form -> PSApi.request.
// Volta da API: load -> render -> patients. No Java: Controller -> Service -> Repository -> banco.
const PSApp = {
    // data guarda as listas recebidas do servidor; navigationVersion identifica a navegação mais recente.
    data: {},
    navigationVersion: 0,
    labels: {ATIVO:'Ativo',INATIVO:'Inativo',AGENDADO:'Agendado',FINALIZADO:'Finalizado',CANCELADO:'Cancelado',PAGO:'Pago',PENDENTE:'Pendente',ATRASADO:'Em atraso',PIX:'Pix',DINHEIRO:'Dinheiro',CARTAO_CREDITO:'Cartão de crédito',CARTAO_DEBITO:'Cartão de débito',BOLETO:'Boleto',CONVENIO:'Convênio'},
    esc(v) { return AJUDA.escaparHtml(v == null ? '' : v); },
    // Funções de apresentação formatam dinheiro/data; admin/staff são getters calculados do perfil.
    money(v) { return Number(v || 0).toLocaleString('pt-BR',{style:'currency',currency:'BRL'}); },
    date(v) { return v ? new Date(v.length===10 ? v+'T12:00:00' : v).toLocaleString('pt-BR',{dateStyle:'short',...(v.length>10?{timeStyle:'short'}:{})}) : 'Não informado'; },
    get admin() { return this.user.role === 'ADMINISTRADOR'; },
    get staff() { return this.user.role !== 'PACIENTE'; },
    badge(value) { return `<span class="ps-badge" data-status="${this.esc(value)}">${this.esc(this.labels[value]||value)}</span>`; },
    canTreat(t) { return this.admin || (this.staff && this.data.consultas.find(c=>c.idConsulta===t.idConsulta)?.idDentista===this.user.idDentista); },
    name(type,id) { const keys={pacientes:'idPaciente',dentistas:'idDentista',convenios:'idConvenio'}; const item=(this.data[type]||[]).find(x=>x[keys[type]]===id); return item?.nomeCompleto || item?.nome || `#${id}`; },
    async load() {
        // map cria uma requisição GET por recurso; Promise.all aguarda todas em paralelo.
        // As listas respeitam as autorizações do backend; dentistas não consultam o financeiro.
        const names=['pacientes','dentistas','convenios','procedimentos','consultas','tratamentos'];
        const values=await Promise.all([...names.map(n=>PSApi.request('/api/'+n)),this.user.role!=='DENTISTA'?PSApi.request('/api/financeiro'):Promise.resolve([])]);
        const next={}; names.forEach((n,i)=>next[n]=values[i]);next.financeiro=values[names.length];this.data=next;this.loadedAt=Date.now();
        // Só substitui data após todas as leituras darem certo; loadedAt marca a atualização do cache.
    },
    message(text,error=false) { const el=document.getElementById('ps-feedback');if(!el)return;el.textContent=text;el.dataset.error=error; },
    section(title,body) { return `<section class="cartao ps-section"><h2>${this.esc(title)}</h2>${body}</section>`; },
    button(text,action,index) { return `<button type="button" class="btn ${action.endsWith('-new')?'btn-acento':'btn-secundario'}" data-action="${action}" data-index="${index}">${this.esc(text)}</button>`; },
    table(headers,rows) {
        // Recebe títulos e linhas já preparados; lista vazia gera uma mensagem em vez de tabela vazia.
        if(!rows.length) return '<div class="ps-empty"><i class="ri-inbox-2-line" aria-hidden="true"></i><p>Ainda não há registros por aqui.</p><span>Os novos dados aparecerão nesta seção.</span></div>';
        return `<div class="ps-table-wrap"><table class="ps-table"><thead><tr>${headers.map(h=>`<th scope="col">${this.esc(h)}</th>`).join('')}</tr></thead><tbody>${rows.map(row=>`<tr>${row.map(cell=>`<td>${cell}</td>`).join('')}</tr>`).join('')}</tbody></table></div>`;
    },
    options(type,key,label,onlyActive=false) { return (this.data[type]||[]).filter(x=>!onlyActive||x.ativo).map(x=>[x[key],x[label]]); },
    // field descreve um campo como objeto; form transforma essa descrição em elementos HTML.
    field(name,label,type='text',extra={}) { return {name,label,type,...extra}; },
    async form(title,fields,values,onSave) {
        // ?. só chama remove se houver diálogo anterior. createElement cria o novo modal.
        document.getElementById('ps-dialog')?.remove();
        const dialog=document.createElement('dialog'); dialog.id='ps-dialog'; dialog.className='ps-dialog';
        dialog.innerHTML=`<h2>${this.esc(title)}</h2><form><div class="ps-grid">${fields.map(f=>{
            // ?? usa o próximo valor somente em null/undefined; conserva valores como 0.
            const id='ps-field-'+f.name, val=values[f.name]??f.value??'';
            const attrs=`id="${id}" name="${f.name}" ${f.required?'required':''} ${f.min!=null?`min="${f.min}"`:''} ${f.max!=null?`max="${f.max}"`:''} ${f.step?`step="${f.step}"`:''} ${f.maxlength?`maxlength="${f.maxlength}"`:''} ${f.minlength?`minlength="${f.minlength}"`:''} ${f.placeholder?`placeholder="${this.esc(f.placeholder)}"`:''} ${f.pattern?`pattern="${this.esc(f.pattern)}"`:''} ${f.help?`aria-describedby="${id}-help"`:''}`;
            // O descritor escolhe select, textarea ou input; required/pattern também validam no navegador.
            // Essa validação visual complementa, mas não substitui, @Valid e as regras do service.
            let input=f.options?`<select ${attrs}>${!f.required?'<option value="">Não informado</option>':'<option value="">Selecione</option>'}${f.options.map(([k,v])=>`<option value="${this.esc(k)}" ${String(val)===String(k)?'selected':''}>${this.esc(v)}</option>`).join('')}</select>`:
                f.type==='textarea'?`<textarea ${attrs}>${this.esc(val)}</textarea>`:`<input ${attrs} type="${f.type}" value="${this.esc(val)}" ${f.type==='password'?'autocomplete="new-password"':''}>`;
            return `<div><label for="${id}">${this.esc(f.label)}</label>${input}${f.help?`<small class="ps-field-help" id="${id}-help">${this.esc(f.help)}</small>`:''}</div>`;
        }).join('')}</div><p role="alert" class="ps-feedback"></p><div class="ps-toolbar"><button class="btn btn-acento" type="submit">Salvar</button><button class="btn" type="button" id="ps-cancel">Cancelar</button></div></form>`;
        document.body.append(dialog);dialog.showModal();
        // Anexa o diálogo ao documento e o abre; cancelar fecha sem chamar onSave.
        dialog.querySelector('#ps-cancel').onclick=()=>dialog.close();
        dialog.querySelector('form').onsubmit=async event=>{
            // Intercepta Salvar, bloqueia novo envio e coleta os campos pelo atributo name.
            event.preventDefault();const btn=dialog.querySelector('[type=submit]');btn.disabled=true;
            try {
                const result=Object.fromEntries(new FormData(event.target));
                // FormData produz pares nome/valor; fromEntries monta o objeto que será o JSON.
                // Campos numéricos, como idConvenio, viram Number ou null em vez de texto.
                fields.forEach(f=>{if(f.numeric)result[f.name]=result[f.name]===''?null:Number(result[f.name]);});
                const saved = await onSave(result);dialog.close();if(saved===false)return;await this.load();await this.render();this.message('Dados salvos no banco.');
                // Aguarda a gravação real, recarrega as listas e redesenha a tela com os dados atuais.
            }catch(e){dialog.querySelector('[role=alert]').textContent=e.message;}
            finally{btn.disabled=false;}
        };
    },
    async change(path,method,body) { await PSApi.request(path,{method,body});await this.load();await this.render();this.message('Operação concluída.'); },
    async render() {
        // Escolhe a função da página atual; cada função monta o conteúdo a partir de this.data.
        const view=this.page;
        const html=view==='dashboard'?this.dashboard():view==='pacientes'?this.patients():view==='agenda'?this.agenda():view==='procedimentos'?this.treatments():view==='pagamentos'?this.finance():view==='perfil'?this.profile():view==='configuracoes'?await this.settings():view==='paciente-detalhes'?this.details():'Página não encontrada.';
        if(view!==this.page)return;
        // Se a página mudou enquanto aguardávamos, não desenha conteúdo da navegação anterior.
        const descriptions={dashboard:this.staff?'Uma visão clara dos atendimentos e da rotina da clínica.':'Seu cuidado, seus próximos passos e suas informações em um só lugar.',pacientes:'Informações essenciais para um atendimento mais próximo.',agenda:'Organize os próximos encontros e acompanhe cada atendimento.',procedimentos:'Acompanhe o plano de cuidado e os procedimentos de cada tratamento.',pagamentos:this.admin?'Acompanhe cobranças, vencimentos e recebimentos.':'Consulte seus valores e explore as opções de pagamento.',perfil:'Suas informações e seu histórico, sempre à mão.',configuracoes:'Equipe, convênios e os detalhes que fazem a clínica funcionar.','paciente-detalhes':'Informações e histórico de atendimento.'};
        this.main.innerHTML=`<div class="ps-page-intro"><span class="ps-eyebrow">${this.staff?'ESPAÇO DA CLÍNICA':'SEU ESPAÇO'}</span><p>${this.esc(descriptions[view]||'')}</p></div><p id="ps-feedback" class="ps-feedback" role="status" aria-live="polite"></p>${html}`;
        document.title=`${PSLayout.title(this.page)} · Pure Smile`;
        this.main.querySelectorAll('[data-action]').forEach(button=>button.addEventListener('click',()=>this.act(button.dataset.action,Number(button.dataset.index)).catch(e=>this.message(e.message,true))));
        // data-action informa a operação; data-index indica a posição na lista, NÃO o ID do banco.
        document.getElementById('ps-search')?.addEventListener('input',event=>{
            const query=event.target.value.toLocaleLowerCase();this.main.querySelectorAll('tbody tr').forEach(row=>row.hidden=!row.textContent.toLocaleLowerCase().includes(query));
        });
    },
    search() { return '<div class="ps-toolbar"><label for="ps-search">Buscar nesta página</label><input class="input" id="ps-search" type="search" placeholder="Nome, data ou status"></div>'; },
    dashboard() {
        const d=this.data, paid=(d.financeiro||[]).filter(c=>c.status==='PAGO').reduce((sum,c)=>sum+Number(c.valorPago),0);
        const ownConsults=d.consultas.filter(c=>this.user.role!=='DENTISTA'||c.idDentista===this.user.idDentista);
        const due=(d.financeiro||[]).filter(c=>['PENDENTE','ATRASADO'].includes(c.status)).reduce((sum,c)=>sum+Number(c.valorTotal),0);
        const cards=!this.staff?[['Próximas consultas',ownConsults.filter(c=>c.status==='AGENDADO'&&new Date(c.dataConsulta)>=new Date()).length,'ri-calendar-check-line'],['Tratamentos em cuidado',d.tratamentos.filter(t=>t.status==='AGENDADO').length,'ri-heart-pulse-line'],['Total pago',this.money(paid),'ri-checkbox-circle-line'],['Em aberto',this.money(due),'ri-wallet-3-line']]:this.admin?[['Pacientes ativos',d.pacientes.filter(p=>p.ativo).length,'ri-group-line'],['Consultas agendadas',ownConsults.filter(c=>c.status==='AGENDADO').length,'ri-calendar-check-line'],['Tratamentos',d.tratamentos.length,'ri-tooth-line'],['Total recebido',this.money(paid),'ri-wallet-3-line']]:[['Pacientes atendidos',new Set(ownConsults.map(c=>c.idPaciente)).size,'ri-group-line'],['Minhas consultas agendadas',ownConsults.filter(c=>c.status==='AGENDADO').length,'ri-calendar-check-line'],['Atendimentos finalizados',ownConsults.filter(c=>c.status==='FINALIZADO').length,'ri-checkbox-circle-line'],['Meus tratamentos',d.tratamentos.filter(t=>this.canTreat(t)).length,'ri-tooth-line']];
        const upcoming=ownConsults.filter(c=>c.status==='AGENDADO'&&new Date(c.dataConsulta)>=new Date()).sort((a,b)=>a.dataConsulta.localeCompare(b.dataConsulta));
        const notifications=PSApi.preferencias.notificacoes?this.section('Próximas consultas',this.table(['Data','Paciente','Dentista'],upcoming.slice(0,10).map(c=>[this.esc(this.date(c.dataConsulta)),this.esc(this.name('pacientes',c.idPaciente)),this.esc(this.name('dentistas',c.idDentista))]))):'';
        return `<div class="ps-welcome"><div><h2>Olá, ${this.esc(this.user.nomeCompleto.split(' ')[0])}.</h2><p>${this.staff?'Vamos cuidar bem de cada detalhe hoje.':'É bom ter você por aqui. Vamos cuidar do seu sorriso.'}</p></div><span class="ps-date">${this.esc(new Date().toLocaleDateString('pt-BR',{day:'numeric',month:'long'}))}</span></div><div class="ps-stats">${cards.map(([label,value,icon])=>`<article class="ps-stat"><i class="${icon}" aria-hidden="true"></i><p>${this.esc(label)}</p><strong>${this.esc(value)}</strong></article>`).join('')}</div>`+notifications;
    },
    patients() {
        // Só a equipe vê esta listagem; o paciente consulta seus dados em Meu perfil.
        if(!this.staff)return this.section('Acesso restrito','Consulte seus dados em Meu perfil.');
        // map gera uma linha por DTO. O índice i liga cada botão ao item correspondente.
        // CPF não está no DTO nem nas colunas; botões de escrita aparecem só para administrador.
        return this.section('Pacientes',this.search()+(this.admin?this.button('Cadastrar paciente','patient-new',0):'')+this.table(['Nome','Email','Convênio','Estado','Ações'],this.data.pacientes.map((p,i)=>[
            this.esc(p.nomeCompleto),this.esc(p.email),p.idConvenio?this.esc(this.name('convenios',p.idConvenio)):'Particular',this.badge(p.ativo?'ATIVO':'INATIVO'),this.button('Histórico','patient-detail',i)+(this.admin?this.button('Editar','patient-edit',i):'')+(this.admin&&p.ativo?this.button('Desativar','patient-off',i):'')])));
    },
    patientFields(edit=false,forDentist=false) {
        // Os nomes dos campos correspondem ao PacienteRequest. Na edição, o CPF não é solicitado.
        // ... espalha campos opcionais no array; idConvenio usa opções ativas vindas do backend.
        // A senha é obrigatória no cadastro; sexo é texto opcional com orientação M/F.
        return [this.field('nomeCompleto','Nome completo','text',{required:true,maxlength:150}),...(!edit||forDentist?[this.field('cpf','CPF (11 dígitos)','text',{required:true,maxlength:11})]:[]),this.field('email','Email','email',{required:true,maxlength:254}),
            this.field('senha',edit?'Nova senha (opcional)':'Senha inicial','password',{required:!edit,minlength:8,maxlength:72}),this.field('dataNascimento','Nascimento','date',{required:true}),this.field('telefone','Telefone','text',{maxlength:20}),this.field('sexo','Sexo','text',{maxlength:1,placeholder:'M ou F',pattern:'[MmFf]',help:'M = masculino · F = feminino. Campo opcional.'}),this.field('idConvenio','Convênio','select',{numeric:true,options:this.options('convenios','idConvenio','nome',true)})];
    },
    agenda() {
        return this.section('Consultas',this.search()+(this.staff?this.button('Agendar consulta','consult-new',0):'')+this.table(['Data','Paciente','Dentista','Status','Observações','Ações'],[...this.data.consultas].map((c,i)=>[
            this.esc(this.date(c.dataConsulta)),this.esc(this.name('pacientes',c.idPaciente)),this.esc(this.name('dentistas',c.idDentista)),this.badge(c.status),this.esc(c.observacao),
            this.staff&&c.status==='AGENDADO'&&(this.admin||this.user.idDentista===c.idDentista)?this.button('Remarcar','consult-edit',i)+this.button('Finalizar','consult-finish',i)+this.button('Cancelar','consult-cancel',i):'—'])));
    },
    consultFields() {
        return [this.field('idPaciente','Paciente','select',{required:true,numeric:true,options:this.options('pacientes','idPaciente','nomeCompleto',true)}),
            this.field('idDentista','Dentista','select',{required:true,numeric:true,options:this.options('dentistas','idDentista','nomeCompleto',true).filter(([id])=>this.admin||id===this.user.idDentista)}),
            this.field('dataConsulta','Data e hora','datetime-local',{required:true}),this.field('observacao','Observação','textarea',{maxlength:500})];
    },
    treatments() {
        return this.section('Tratamentos',this.search()+(this.staff?this.button('Novo tratamento','treatment-new',0):'')+this.table(['Tratamento','Paciente','Consulta','Status','Ações'],this.data.tratamentos.map((t,i)=>[
            this.esc(t.nome),this.esc(this.name('pacientes',t.idPaciente)),this.esc(this.date(this.data.consultas.find(c=>c.idConsulta===t.idConsulta)?.dataConsulta)),this.badge(t.status),
            this.button('Procedimentos','treatment-items',i)+(this.canTreat(t)&&!t.dataPagamento?this.button('Editar','treatment-edit',i)+this.button('Status','treatment-status',i)+this.button('Excluir','treatment-delete',i):'')])) )+
            (this.staff?this.section('Catálogo de procedimentos',(this.admin?this.button('Novo procedimento','catalog-new',0):'')+this.table(['Nome','Descrição','Preço','Ações'],this.data.procedimentos.map((p,i)=>[this.esc(p.nome),this.esc(p.descricao),this.money(p.preco),this.admin?this.button('Editar','catalog-edit',i)+this.button('Excluir','catalog-delete',i):'—']))):'');
    },
    treatmentFields() {
        return [this.field('nome','Nome do tratamento','text',{required:true,maxlength:150}),this.field('descricao','Descrição','textarea',{maxlength:1000}),
            this.field('idConsulta','Consulta','select',{required:true,numeric:true,options:this.data.consultas.filter(c=>this.admin||c.idDentista===this.user.idDentista).map(c=>[c.idConsulta,`${this.date(c.dataConsulta)} — ${this.name('pacientes',c.idPaciente)}`])}),
            this.field('dataInicio','Início','datetime-local'),this.field('dataFim','Fim','datetime-local')];
    },
    finance() {
        if(this.user.role==='DENTISTA')return this.section('Acesso restrito','O financeiro está disponível à administração.');
        const contas=this.data.financeiro||[], total=contas.filter(c=>c.status==='PAGO').reduce((n,c)=>n+Number(c.valorPago),0),due=contas.filter(c=>['PENDENTE','ATRASADO'].includes(c.status)).reduce((n,c)=>n+Number(c.valorTotal),0);
        return this.section(this.admin?'Gestão financeira':'Meus pagamentos',`<div class="ps-finance-summary"><div><span>${this.admin?'Total recebido':'Total pago'}</span><strong>${this.money(total)}</strong></div><div><span>${this.admin?'A receber':'Em aberto'}</span><strong>${this.money(due)}</strong></div></div><p class="ps-note">${this.admin?'Recebimentos registrados pela clínica.':'Você pode simular um pagamento ou consultar os detalhes de cada tratamento.'} Nenhuma cobrança bancária é realizada por esta tela.</p>`+this.search()+this.table(['Tratamento',...(this.admin?['Paciente']:[]),'Total','Pago','Vencimento','Forma de pagamento','Situação','Ações'],contas.map((c,i)=>[
            this.esc(c.nome),...(this.admin?[this.esc(this.name('pacientes',c.idPaciente))]:[]),this.money(c.valorTotal),this.money(c.valorPago),this.esc(this.date(c.vencimento)),this.esc(this.labels[c.metodoPagamento]||'A definir'),this.badge(c.status),this.admin&&c.status!=='PAGO'&&c.status!=='CANCELADO'?this.button('Cobrança','bill-edit',i)+this.button('Registrar recebimento','bill-pay',i):!this.admin?this.button(c.status==='PAGO'?'Ver pagamento':'Ver detalhes','payment-detail',i)+(['PENDENTE','ATRASADO'].includes(c.status)&&Number(c.valorTotal)>0?this.button('Simular pagamento','payment-simulate',i):''):this.esc(this.date(c.dataPagamento))])));
    },
    profile() {
        return this.section('Minha conta',`<p>${this.esc(this.user.nomeCompleto)} · ${this.esc(this.user.email)} · ${this.esc(this.user.role)}</p><div class="ps-toolbar">${this.button('Editar nome e email','profile',0)}${this.button('Trocar senha','password',0)}${this.button('Preferências','preferences',0)}</div><p>Ao alterar nome, email ou senha, entre novamente.</p>`)+(this.user.idPaciente?this.details(this.user.idPaciente):'');
    },
    details(id) {
        // Usa o ID fornecido pelo perfil ou o parâmetro ?id= da URL para encontrar o paciente.
        const patient=this.data.pacientes.find(p=>p.idPaciente===(id||Number(new URLSearchParams(location.search).get('id'))));
        if(!patient)return this.section('Paciente','Paciente não encontrado ou sem acesso.');
        // filter seleciona consultas/tratamentos desse idPaciente; map prepara as linhas do histórico.
        return this.section('Dados do paciente',`<p>${this.esc(patient.nomeCompleto)} · ${this.esc(patient.email)}</p><p>Telefone: ${this.esc(patient.telefone)} · Nascimento: ${this.esc(this.date(patient.dataNascimento))}</p>`)+
            this.section('Histórico de consultas',this.table(['Data','Dentista','Status','Observação'],this.data.consultas.filter(c=>c.idPaciente===patient.idPaciente).map(c=>[this.esc(this.date(c.dataConsulta)),this.esc(this.name('dentistas',c.idDentista)),this.esc(c.status),this.esc(c.observacao)])))+
            this.section('Histórico de tratamentos',this.table(['Nome','Status','Descrição'],this.data.tratamentos.filter(t=>t.idPaciente===patient.idPaciente).map(t=>[this.esc(t.nome),this.esc(t.status),this.esc(t.descricao)])));
    },
    async settings() {
        if(!this.admin)return this.section('Acesso restrito','Somente administradores podem gerenciar a clínica.');
        this.config=await PSApi.request('/api/configuracoes');
        return this.section('Clínica',`<p>${this.esc(this.config.nomeClinica||'Pure Smile')}</p>`+this.button('Editar configurações','clinic',0))+
            this.section('Dentistas',this.button('Cadastrar dentista','dentist-new',0)+this.table(['Nome','Email','CRO','Especialidade','Estado','Ações'],this.data.dentistas.map((d,i)=>[this.esc(d.nomeCompleto),this.esc(d.email),this.esc(d.cro),this.esc(d.especialidade),d.ativo?'Ativo':'Inativo',this.button('Editar','dentist-edit',i)+(d.ativo?this.button('Desativar','dentist-off',i):'')])) )+
            this.section('Convênios',this.button('Cadastrar convênio','agreement-new',0)+this.table(['Nome','CNPJ','Email','Estado','Ações'],this.data.convenios.map((c,i)=>[this.esc(c.nome),this.esc(c.cnpj),this.esc(c.email),c.ativo?'Ativo':'Inativo',this.button('Editar','agreement-edit',i)+(c.ativo?this.button('Desativar','agreement-off',i):'')])));
    },
    async act(action,i) {
        // save cria uma função de gravação: recebe os valores do formulário e chama PSApi.request.
        const f=(...args)=>this.field(...args), save=(path,method='POST',transform=x=>x)=>async values=>PSApi.request(path,{method,body:transform(values)});
        if(action==='patient-detail'){await this.navigate(`paciente-detalhes.html?id=${this.data.pacientes[i].idPaciente}`);return;}
        if(action==='payment-simulate')return this.simulate(this.data.financeiro[i]);
        if(action==='payment-detail')return this.paymentDetails(this.data.financeiro[i]);
        if(action.startsWith('patient-')) {
            // Para cadastrar não há item existente; || {} fornece um objeto vazio como base.
            const p=this.data.pacientes[i]||{},edit=action==='patient-edit';
            // Desativar pede confirmação e envia DELETE com idPaciente; não usa o índice como ID.
            if(action==='patient-off'){if(confirm('Desativar este paciente?'))await this.change('/api/pacientes/'+p.idPaciente,'DELETE');return;}
            // Edição usa PUT /api/pacientes/{id}; cadastro usa POST /api/pacientes.
            // A transformação retira senha vazia e normaliza sexo antes de enviar o JSON.
            return this.form(edit?'Editar paciente':'Cadastrar paciente',this.patientFields(edit),edit?{...p,sexo:/^[MF]$/i.test(p.sexo||'')?p.sexo.toUpperCase():''}:{},save('/api/pacientes'+(edit?'/'+p.idPaciente:''),edit?'PUT':'POST',v=>{if(!v.senha)delete v.senha;v.sexo=v.sexo.toUpperCase();return v;}));
        }
        if(action.startsWith('consult-')) {
            const c=this.data.consultas[i]||{};
            if(['consult-finish','consult-cancel'].includes(action)){
                if(confirm('Confirmar alteração de status?'))await this.change(`/api/consultas/${c.idConsulta}/status?status=${action==='consult-finish'?'FINALIZADO':'CANCELADO'}`,'PATCH');return;
            }
            const edit=action==='consult-edit';return this.form(edit?'Remarcar consulta':'Agendar consulta',this.consultFields(),edit?c:{idDentista:this.user.idDentista},save('/api/consultas'+(edit?'/'+c.idConsulta:''),edit?'PUT':'POST'));
        }
        if(action.startsWith('catalog-')) {
            const p=this.data.procedimentos[i]||{},edit=action==='catalog-edit';
            if(action==='catalog-delete'){if(confirm('Excluir este procedimento do catálogo?'))await this.change('/api/procedimentos/'+p.idProcedimento,'DELETE');return;}
            return this.form(edit?'Editar procedimento':'Novo procedimento',[f('nome','Nome','text',{required:true,maxlength:150}),f('descricao','Descrição','textarea',{maxlength:1000}),f('preco','Preço','number',{required:true,numeric:true,min:0,max:99999999.99,step:'0.01'})],edit?p:{},save('/api/procedimentos'+(edit?'/'+p.idProcedimento:''),edit?'PUT':'POST'));
        }
        if(action.startsWith('treatment-')) {
            const t=this.data.tratamentos[i]||{};
            if(action==='treatment-delete'){if(confirm('Excluir este tratamento e seus procedimentos?'))await this.change('/api/tratamentos/'+t.idTratamento,'DELETE');return;}
            if(action==='treatment-items')return this.items(t);
            if(action==='treatment-status')return this.form('Status do tratamento',[f('status','Status','select',{required:true,options:['AGENDADO','FINALIZADO','CANCELADO'].map(s=>[s,s])})],t,async v=>PSApi.request(`/api/tratamentos/${t.idTratamento}/status?status=${v.status}`,{method:'PATCH'}));
            const edit=action==='treatment-edit';return this.form(edit?'Editar tratamento':'Novo tratamento',this.treatmentFields(),edit?t:{},save('/api/tratamentos'+(edit?'/'+t.idTratamento:''),edit?'PUT':'POST',v=>{v.idPaciente=this.data.consultas.find(c=>c.idConsulta===v.idConsulta).idPaciente;v.dataInicio=v.dataInicio||null;v.dataFim=v.dataFim||null;return v;}));
        }
        if(action.startsWith('bill-')) {
            const c=this.data.financeiro[i],methods=['PIX','DINHEIRO','CARTAO_CREDITO','CARTAO_DEBITO','BOLETO','CONVENIO'].map(x=>[x,x]);
            return action==='bill-edit'?this.form('Dados da cobrança',[f('vencimento','Vencimento','date',{required:true}),f('metodoPagamento','Método','select',{required:true,options:methods})],c,save('/api/financeiro/'+c.idTratamento,'PUT')):
                this.form('Registrar quitação integral',[f('valorPago','Valor recebido','number',{required:true,numeric:true,min:0.01,step:'0.01'}),f('metodoPagamento','Método','select',{required:true,options:methods})],{...c,valorPago:c.valorTotal},save(`/api/financeiro/${c.idTratamento}/pagamento`));
        }
        if(action==='profile')return this.form('Editar minha conta',[f('nomeCompleto','Nome','text',{required:true,maxlength:150}),f('email','Email','email',{required:true,maxlength:254})],this.user,async v=>{await PSApi.request('/api/auth/me',{method:'PUT',body:v});location.replace('/HTML/login.html');return false;});
        if(action==='password')return this.form('Alterar senha',[f('senhaAtual','Senha atual','password',{required:true}),f('novaSenha','Nova senha','password',{required:true,minlength:8,maxlength:72})],{},async v=>{await PSApi.request('/api/auth/senha',{method:'PUT',body:v});location.replace('/HTML/login.html');return false;});
        if(action==='preferences')return this.form('Preferências',[f('tema','Tema','select',{required:true,options:[['light','Claro'],['dark','Escuro']]}),f('notificacoes','Mostrar próximas consultas no início','select',{required:true,options:[['true','Sim'],['false','Não']]})],PSApi.preferencias,async v=>{PSApi.preferencias=await PSApi.request('/api/auth/preferencias',{method:'PUT',body:{...v,notificacoes:v.notificacoes==='true'}});document.documentElement.dataset.theme=v.tema;localStorage.setItem('ps-tema',v.tema);});
        if(action==='clinic')return this.form('Configurações da clínica',[f('nomeClinica','Nome da clínica','text',{required:true,maxlength:150}),f('telefone','Telefone','text',{maxlength:20}),f('endereco','Endereço','text',{maxlength:500})],this.config,save('/api/configuracoes','PUT'));
        if(action.startsWith('dentist-')) {
            const d=this.data.dentistas[i]||{},edit=action==='dentist-edit';
            if(action==='dentist-off'){if(confirm('Desativar este dentista?'))await this.change('/api/dentistas/'+d.idDentista,'DELETE');return;}
            const fields=this.patientFields(edit,true).filter(x=>!['sexo','idConvenio'].includes(x.name));fields.push(f('cro','CRO','text',{required:true,maxlength:30}),f('especialidade','Especialidade','text',{required:true,maxlength:100}));
            return this.form(edit?'Editar dentista':'Cadastrar dentista',fields,edit?d:{},save('/api/dentistas'+(edit?'/'+d.idDentista:''),edit?'PUT':'POST',v=>{if(!v.senha)delete v.senha;return v;}));
        }
        if(action.startsWith('agreement-')) {
            const c=this.data.convenios[i]||{},edit=action==='agreement-edit';
            if(action==='agreement-off'){if(confirm('Desativar este convênio?'))await this.change('/api/convenios/'+c.idConvenio,'DELETE');return;}
            return this.form(edit?'Editar convênio':'Cadastrar convênio',[f('nome','Nome','text',{required:true,maxlength:150}),f('cnpj','CNPJ (14 dígitos)','text',{required:true,maxlength:14}),f('email','Email','email',{required:true,maxlength:100}),f('telefone','Telefone','text',{maxlength:20}),f('coberturaDescricao','Cobertura','textarea',{maxlength:500})],edit?c:{},save('/api/convenios'+(edit?'/'+c.idConvenio:''),edit?'PUT':'POST'));
        }
    },
    async items(t) {
        const items=await PSApi.request(`/api/tratamentos/${t.idTratamento}/procedimentos`);
        document.getElementById('ps-dialog')?.remove();const dialog=document.createElement('dialog');dialog.id='ps-dialog';dialog.className='ps-dialog';
        dialog.innerHTML=`<h2>${this.esc(t.nome)}</h2>${this.table(['Procedimento','Quantidade','Preço unitário','Ações'],items.map((p,i)=>[this.esc(p.nome),this.esc(p.quantidade),this.money(p.precoUnitario),this.canTreat(t)&&!t.dataPagamento?this.button('Remover','item-remove',i):'—']))}<div class="ps-toolbar">${this.canTreat(t)&&!t.dataPagamento?this.button('Adicionar ou ajustar quantidade','item-add',0):''}<button class="btn" id="fecharItens">Fechar</button></div><p role="alert"></p>`;
        document.body.append(dialog);dialog.showModal();dialog.querySelector('#fecharItens').onclick=()=>dialog.close();
        dialog.querySelectorAll('[data-action]').forEach(btn=>btn.onclick=async()=>{
            try {
                if(btn.dataset.action==='item-remove'){await PSApi.request(`/api/tratamentos/${t.idTratamento}/procedimentos/${items[Number(btn.dataset.index)].idProcedimento}`,{method:'DELETE'});dialog.close();return this.items(t);}
                dialog.close();return this.form('Procedimentos do tratamento',[this.field('idProcedimento','Procedimento','select',{required:true,numeric:true,options:this.data.procedimentos.map(p=>[p.idProcedimento,`${p.nome} — ${this.money(p.preco)}`])}),this.field('quantidade','Quantidade','number',{required:true,numeric:true,min:1,max:1000,value:1})],{},async v=>PSApi.request(`/api/tratamentos/${t.idTratamento}/procedimentos`,{method:'PUT',body:v}));
            }catch(e){dialog.querySelector('[role=alert]').textContent=e.message;}
        });
    },
    dialog(title,body) {
        document.getElementById('ps-dialog')?.remove();
        const dialog=document.createElement('dialog');dialog.id='ps-dialog';dialog.className='ps-dialog';dialog.setAttribute('aria-labelledby','ps-dialog-title');
        dialog.innerHTML=`<div class="ps-dialog-heading"><div><span class="ps-eyebrow">PURE SMILE</span><h2 id="ps-dialog-title">${this.esc(title)}</h2></div><button class="ps-close" type="button" aria-label="Fechar">×</button></div>${body}`;
        document.body.append(dialog);dialog.querySelector('.ps-close').onclick=()=>dialog.close();dialog.showModal();return dialog;
    },
    paymentDetails(c) {
        return this.dialog('Detalhes do pagamento',`<p class="ps-note">${this.esc(c.nome)}</p><div class="ps-finance-summary"><div><span>Valor do tratamento</span><strong>${this.money(c.valorTotal)}</strong></div><div><span>Valor pago</span><strong>${this.money(c.valorPago)}</strong></div></div><p>${this.badge(c.status)} · Vencimento: ${this.esc(this.date(c.vencimento))}</p>${c.dataPagamento?`<p>Registrado em ${this.esc(this.date(c.dataPagamento))} · ${this.esc(this.labels[c.metodoPagamento]||c.metodoPagamento||'Não informado')}</p>`:'<p class="ps-note">O pagamento ainda não foi registrado pela clínica.</p>'}${this.table(['Procedimento','Quantidade','Valor unitário'],c.itens.map(item=>[this.esc(item.nome),this.esc(item.quantidade),this.money(item.precoUnitario)]))}`);
    },
    simulate(c) {
        const dialog=this.dialog('Simular pagamento',`<p class="ps-note">Explore uma forma de pagamento para <strong>${this.esc(c.nome)}</strong>.</p><div class="ps-simulation-total"><span>Valor a simular</span><strong>${this.money(c.valorTotal)}</strong></div><form id="ps-simulation"><div class="ps-grid"><div><label for="ps-payment-method">Forma de pagamento</label><select id="ps-payment-method" required><option value="PIX">Pix</option><option value="CARTAO_CREDITO">Cartão de crédito</option><option value="BOLETO">Boleto</option></select></div></div><p class="ps-disclaimer"><i class="ri-information-line" aria-hidden="true"></i>Simulação: não cobra valores, não pede dados bancários e não quita o tratamento.</p><button class="btn btn-acento" type="submit">Simular pagamento</button></form><div id="ps-simulation-result" role="status" aria-live="polite"></div>`);
        dialog.querySelector('form').onsubmit=event=>{
            event.preventDefault();const method=dialog.querySelector('select').value;
            dialog.querySelector('#ps-simulation-result').innerHTML=`<div class="ps-simulation-success"><i class="ri-checkbox-circle-line" aria-hidden="true"></i><h3>Simulação concluída</h3><p>${this.money(c.valorTotal)} via ${this.esc(this.labels[method])}.</p><p>Nenhum pagamento foi realizado. Sua cobrança continua ${this.esc(this.labels[c.status].toLowerCase())}; combine a quitação com a clínica.</p></div>`;
            dialog.querySelector('[type=submit]').textContent='Simular outra forma';
        };
    },
    bindNavigation() {
        // Registra os eventos uma vez. Links internos trocam o conteúdo sem recarregar todo o HTML.
        if(this.navigationBound)return;this.navigationBound=true;
        document.addEventListener('click',event=>{
            const link=event.target.closest('a[href]');if(!link||event.defaultPrevented||event.button!==0||event.ctrlKey||event.metaKey||event.shiftKey||event.altKey||link.target==='_blank'||link.hasAttribute('download'))return;
            const url=new URL(link.href,location.href);
            if(url.origin!==location.origin||!this.isAppUrl(url))return;
            event.preventDefault();if(this.booting){this.pendingUrl=url.href;return;}this.navigate(url.href).catch(e=>this.message(e.message,true));
        });
        window.addEventListener('popstate',()=>this.navigate(location.href,false).catch(e=>this.message(e.message,true)));
        // popstate mantém os botões Voltar/Avançar do navegador funcionando nesta navegação.
    },
    isAppUrl(url) { return /^\/HTML\/(dashboard|pacientes|agenda|procedimentos|pagamentos|perfil|configuracoes|paciente-detalhes)\.html$/.test(url.pathname); },
    async navigate(href,push=true) {
        // URL interpreta o destino; pushState atualiza o endereço sem novo carregamento da página.
        const url=new URL(href,location.href);if(!this.isAppUrl(url))return;
        const version=++this.navigationVersion;
        document.getElementById('ps-dialog')?.remove();
        if(push&&url.href!==location.href)history.pushState({},'',url);
        this.page=url.pathname.split('/').pop().replace('.html','');
        await PSLayout.render();await this.render();window.scrollTo({top:0,behavior:'instant'});
        this.main.focus({preventScroll:true});
        if(Date.now()-this.loadedAt>15000){
            // Depois de 15 segundos, atualiza dados mantendo o conteúdo visível; aria-busy sinaliza a espera.
            this.main.setAttribute('aria-busy','true');
            try{await this.load();if(version===this.navigationVersion)await this.render();}
            catch(e){if(version===this.navigationVersion)this.message('Não foi possível atualizar os dados. '+e.message,true);}
            finally{if(version===this.navigationVersion)this.main.removeAttribute('aria-busy');}
        }
    },
    async start() {
        // Ponto inicial: encontra o main, confirma a sessão, carrega a API e monta a primeira tela.
        this.main=document.querySelector('main.content');
        this.booting=true;this.bindNavigation();
        if(!this.main.children.length)this.main.innerHTML='<div class="ps-skeleton" aria-label="Preparando seu espaço"><span></span><span></span><span></span></div>';
        document.querySelectorAll('.modal-fundo').forEach(el=>el.remove());
        try {
            this.user=await PSApi.session();this.page=location.pathname.split('/').pop().replace('.html','');this.main.tabIndex=-1;
            await this.load();await this.render();this.booting=false;if(this.pendingUrl){const url=this.pendingUrl;this.pendingUrl=null;await this.navigate(url);}
        }catch(e){this.booting=false;this.main.textContent=e.message;const retry=document.createElement('button');retry.className='btn';retry.textContent='Tentar novamente';retry.onclick=()=>this.start();this.main.append(retry);}
    }
};
document.addEventListener('DOMContentLoaded',()=>PSApp.start());
