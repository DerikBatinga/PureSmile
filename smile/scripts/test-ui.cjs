const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const vm=require('node:vm');

function app() {
    const calls=[];
    const location={href:'http://localhost:8080/HTML/dashboard.html'};
    const context={
        document:{addEventListener(){},getElementById(){return null;},title:''},
        window:{scrollTo(){},addEventListener(){}},location,URL,Date,console,
        history:{pushState(_,__,url){location.href=url.href;}},
        AJUDA:{escaparHtml:value=>String(value).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))},
        PSApi:{preferencias:{notificacoes:true},request:async(...args)=>{calls.push(args);}},
        PSLayout:{render:async()=>{},title:()=>''}
    };
    const source=fs.readFileSync(path.join(__dirname,'../src/main/java/com/pure/smile/view/JS/app.js'),'utf8');
    const result=vm.runInNewContext(source+'\nPSApp;',context);
    result.data={pacientes:[{idPaciente:1,nomeCompleto:'Carla',cpf:'99000000011',ativo:true}],dentistas:[],convenios:[],procedimentos:[],consultas:[],tratamentos:[],financeiro:[{status:'PAGO',valorPago:230},{status:'PENDENTE',valorTotal:150}]};
    return {result,calls,context};
}

test('indicadores de paciente representam pagamentos, não receita ou quantidade de pacientes',()=>{
    const {result}=app();result.user={role:'PACIENTE',nomeCompleto:'Carla Souza'};
    const html=result.dashboard();
    assert.match(html,/Total pago/);assert.match(html,/Em aberto/);
    assert.doesNotMatch(html,/Recebido|Total recebido|Pacientes ativos|Pacientes atendidos/);
});
test('visão e histórico do dentista não renderizam CPF mesmo se houver dados antigos em memória',()=>{
    const {result}=app();result.user={role:'DENTISTA',nomeCompleto:'Ana Ribeiro'};
    assert.doesNotMatch(result.patients(),/CPF|99000000011/);
    assert.doesNotMatch(result.details(1),/CPF|99000000011/);
    result.user.role='ADMINISTRADOR';assert.doesNotMatch(result.patients(),/CPF|99000000011/);assert.doesNotMatch(result.details(1),/CPF|99000000011/);
});
test('CPF aparece apenas no cadastro de paciente e sexo possui a orientação M ou F',()=>{
    const {result}=app();
    assert.equal(result.patientFields(false).some(f=>f.name==='cpf'),true);
    assert.equal(result.patientFields(true).some(f=>f.name==='cpf'),false);
    const sexo=result.patientFields(false).find(f=>f.name==='sexo');
    assert.equal(sexo.type,'text');assert.equal(sexo.placeholder,'M ou F');assert.match(sexo.help,/masculino.*feminino/);
});
test('simular pagamento não chama API nem altera a cobrança',()=>{
    const {result,calls}=app();let markup='';
    const form={},output={innerHTML:''},button={textContent:''};
    result.dialog=(_,html)=>{markup=html;return {querySelector:selector=>selector==='form'?form:selector==='select'?{value:'PIX'}:selector==='#ps-simulation-result'?output:button};};
    const bill={nome:'Plano preventivo',valorTotal:230,status:'PENDENTE'};
    result.simulate(bill);form.onsubmit({preventDefault(){}});
    assert.match(markup,/Simular pagamento/);assert.match(output.innerHTML,/Simulação concluída/);
    assert.match(output.innerHTML,/Nenhum pagamento foi realizado/);
    assert.equal(calls.length,0);assert.equal(bill.status,'PENDENTE');assert.equal(bill.valorTotal,230);
});
test('troca de seção mantém o mesmo conteúdo principal e usa histórico sem recarregar a página',async()=>{
    const {result,context}=app();let renders=0;
    const main={focus(){},setAttribute(){},removeAttribute(){}};
    result.main=main;result.loadedAt=Date.now();result.render=async()=>{renders++;};
    await result.navigate('agenda.html');
    assert.equal(result.main,main);assert.equal(result.page,'agenda');assert.equal(renders,1);
    assert.equal(context.location.href,'http://localhost:8080/HTML/agenda.html');
    assert.equal(result.isAppUrl(new URL('http://localhost:8080/HTML/login.html')),false);
});
test('login inicializa sem elementos antigos e o botão alterna a visibilidade da senha',()=>{
    const handlers={};
    const elements={email:{},senha:{type:'password'},btnEntrar:{},toggleSenha:{addEventListener:(_,fn)=>{handlers.toggle=fn;}},formLogin:{append(){},addEventListener:(_,fn)=>{handlers.submit=fn;}}};
    const document={querySelector:selector=>selector==='.login-card_sub'?{textContent:''}:null,getElementById:id=>elements[id],createElement:()=>({setAttribute(){}})};
    const source=fs.readFileSync(path.join(__dirname,'../src/main/java/com/pure/smile/view/JS/login.js'),'utf8');
    vm.runInNewContext(source,{document});
    assert.equal(typeof handlers.submit,'function');handlers.toggle();assert.equal(elements.senha.type,'text');handlers.toggle();assert.equal(elements.senha.type,'password');
});
