#!/usr/bin/env python3
"""Cria exemplos locais pela API; não apaga nem redefine registros existentes."""
import argparse
import http.cookiejar
import json
import os
from datetime import datetime, timedelta
from urllib.error import HTTPError
from urllib.parse import urlencode, urlparse
from urllib.request import HTTPCookieProcessor, Request, build_opener
from zoneinfo import ZoneInfo


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:8080')
    parser.add_argument('--admin', default='admin.demo@puresmile.test')
    args = parser.parse_args()
    parsed = urlparse(args.url)
    if parsed.scheme != 'http' or parsed.hostname not in ('localhost', '127.0.0.1') or parsed.username or parsed.password:
        parser.error('Este script de demonstração só aceita HTTP local, sem credenciais na URL.')
    password = os.environ.get('PURESMILE_DEMO_PASSWORD')
    if not password:
        parser.error('Defina PURESMILE_DEMO_PASSWORD com a senha de demonstração.')
    opener = build_opener(HTTPCookieProcessor(http.cookiejar.CookieJar()))
    token = None

    def request(path, method='GET', body=None, form=False):
        headers = {}
        if method != 'GET':
            headers[token['headerName']] = token['token']
        payload = None
        if body is not None:
            payload = (urlencode(body) if form else json.dumps(body)).encode()
            headers['Content-Type'] = 'application/x-www-form-urlencoded' if form else 'application/json'
        try:
            with opener.open(Request(args.url.rstrip('/') + path, data=payload, headers=headers, method=method), timeout=25) as response:
                data = response.read()
                return json.loads(data) if data and 'json' in response.headers.get('Content-Type', '') else None
        except HTTPError as error:
            # Nunca mostrar senha, cookies ou o corpo enviado em erros.
            raise SystemExit(f'Falha na API: {method} {path} retornou HTTP {error.code}. Verifique o servidor e as credenciais.') from None

    token = request('/api/auth/csrf')
    request('/api/auth/login', 'POST', {'email': args.admin, 'senha': password}, form=True)
    token = request('/api/auth/csrf')  # O login renova a proteção CSRF.
    if request('/api/auth/me')['role'] != 'ADMINISTRADOR':
        raise SystemExit('A conta informada precisa ser administradora.')

    def ensure(resource, field, value, payload):
        existing = next((item for item in request('/api/' + resource) if item.get(field) == value), None)
        if existing:
            return existing
        request('/api/' + resource, 'POST', payload)
        return next(item for item in request('/api/' + resource) if item.get(field) == value)

    agreement = ensure('convenios', 'cnpj', '99000000000100', {
        'nome': 'Sorriso Saúde', 'cnpj': '99000000000100',
        'email': 'convenio.demo@puresmile.test', 'telefone': '00000000000',
        'coberturaDescricao': 'Avaliações e procedimentos preventivos.'})
    for index, name in enumerate(('Odonto Essencial', 'Bem Viver Dental', 'Horizonte Odonto', 'Pleno Sorriso', 'Vida Dental'), 2):
        ensure('convenios', 'cnpj', f'99000000000{index:03d}', {
            'nome': name, 'cnpj': f'99000000000{index:03d}',
            'email': f'convenio{index}@puresmile.test', 'telefone': '00000000000',
            'coberturaDescricao': 'Plano de exemplo para avaliações e acompanhamento odontológico.'})
    doctors = []
    specialties = ('Clínica geral', 'Ortodontia', 'Endodontia', 'Odontopediatria', 'Periodontia', 'Implantodontia')
    for index, name in enumerate(('Ana Ribeiro', 'Bruno Martins', 'Camila Rocha', 'Felipe Santos', 'Helena Castro', 'Rafael Lima'), 1):
        doctors.append(ensure('dentistas', 'email', f'dentista{index}.demo@puresmile.test', {
            'nomeCompleto': name, 'cpf': f'9900000000{index}', 'email': f'dentista{index}.demo@puresmile.test',
            'senha': password, 'dataNascimento': '1990-05-10', 'telefone': '00000000000',
            'cro': f'SP-1000{index}', 'especialidade': specialties[index - 1]}))
    patients = []
    for index, name in enumerate(('Carla Souza', 'Diego Almeida', 'Elisa Fernandes', 'Gabriel Oliveira', 'Isabela Ferreira', 'João Mendes', 'Luiza Barbosa', 'Marcos Pereira'), 1):
        patients.append(ensure('pacientes', 'email', f'paciente{index}.demo@puresmile.test', {
            'nomeCompleto': name, 'cpf': f'9900000001{index}', 'email': f'paciente{index}.demo@puresmile.test',
            'senha': password, 'dataNascimento': '1998-03-15', 'telefone': '00000000000',
            'sexo': None, 'idConvenio': agreement['idConvenio'] if index == 1 else None}))
    cleaning = ensure('procedimentos', 'nome', 'Limpeza', {'nome': 'Limpeza', 'descricao': 'Profilaxia e remoção de placa bacteriana.', 'preco': 150})
    evaluation = ensure('procedimentos', 'nome', 'Avaliação', {'nome': 'Avaliação', 'descricao': 'Avaliação clínica e planejamento do cuidado.', 'preco': 80})
    for name, description, price in (
            ('Restauração', 'Reconstrução da estrutura dental em resina.', 220),
            ('Radiografia', 'Imagem para apoio ao diagnóstico odontológico.', 60),
            ('Aplicação de flúor', 'Aplicação preventiva de flúor.', 90),
            ('Clareamento', 'Clareamento dental supervisionado.', 650),
            ('Extração simples', 'Remoção de elemento dental com indicação clínica.', 280),
            ('Tratamento de canal', 'Tratamento endodôntico.', 850),
            ('Manutenção ortodôntica', 'Acompanhamento e ajuste ortodôntico.', 180),
            ('Raspagem periodontal', 'Tratamento e cuidado periodontal.', 260),
            ('Selante', 'Proteção preventiva da superfície dental.', 110),
            ('Prótese provisória', 'Confecção e adaptação de prótese provisória.', 450)):
        ensure('procedimentos', 'nome', name, {'nome': name, 'descricao': description, 'preco': price})
    now = datetime.now(ZoneInfo('America/Sao_Paulo')).replace(tzinfo=None)
    scenarios = [('Plano preventivo', 0, False, False),
                 ('Avaliação e acompanhamento', 1, True, False),
                 ('Cuidado preventivo concluído', 0, True, True),
                 ('Restauração e acompanhamento', 2, False, False),
                 ('Plano de saúde bucal', 3, False, False),
                 ('Avaliação ortodôntica', 4, True, False),
                 ('Manutenção preventiva', 5, True, True),
                 ('Acompanhamento periódico', 6, False, False),
                 ('Cuidados iniciais', 7, False, False),
                 ('Profilaxia e revisão', 2, True, True)]
    for offset, (name, index, finished, paid) in enumerate(scenarios, 1):
        treatment = next((t for t in request('/api/tratamentos') if t['nome'] == name and t['idPaciente'] == patients[index]['idPaciente']), None)
        if treatment:  # Não refazer operações financeiras nem desfazer alterações dos testes manuais.
            continue
        observation = name + ' — avaliação e acompanhamento'
        consultation = next((c for c in request('/api/consultas') if c.get('observacao') == observation), None)
        if consultation is None:
            date = (now + timedelta(days=offset)).replace(hour=9 + offset, minute=0, second=0, microsecond=0)
            request('/api/consultas', 'POST', {'idPaciente': patients[index]['idPaciente'],
                    'idDentista': doctors[index % len(doctors)]['idDentista'], 'dataConsulta': date.isoformat(), 'observacao': observation})
            consultation = next(c for c in request('/api/consultas') if c.get('observacao') == observation)
        request('/api/tratamentos', 'POST', {'nome': name, 'descricao': 'Avaliação e acompanhamento da saúde bucal.',
                'idPaciente': patients[index]['idPaciente'], 'idConsulta': consultation['idConsulta']})
        treatment = next(t for t in request('/api/tratamentos') if t['nome'] == name and t['idPaciente'] == patients[index]['idPaciente'])
        tid = treatment['idTratamento']
        for procedure in (cleaning, evaluation):
            request(f'/api/tratamentos/{tid}/procedimentos', 'PUT', {'idProcedimento': procedure['idProcedimento'], 'quantidade': 1})
        due = now.date() + timedelta(days=-1 if finished and not paid else 7)
        request(f'/api/financeiro/{tid}', 'PUT', {'vencimento': due.isoformat(), 'metodoPagamento': 'PIX' if paid else 'DINHEIRO'})
        if finished:
            request(f'/api/consultas/{consultation["idConsulta"]}/status?status=FINALIZADO', 'PATCH')
            request(f'/api/tratamentos/{tid}/status?status=FINALIZADO', 'PATCH')
        if paid:
            request(f'/api/financeiro/{tid}/pagamento', 'POST', {'valorPago': 230, 'metodoPagamento': 'PIX'})

    # Verificar também que todas as contas criadas conseguem se autenticar.
    for email in [args.admin] + [f'dentista{i}.demo@puresmile.test' for i in range(1, 7)] + [f'paciente{i}.demo@puresmile.test' for i in range(1, 9)]:
        request('/api/auth/logout', 'POST')
        token = request('/api/auth/csrf')
        request('/api/auth/login', 'POST', {'email': email, 'senha': password}, form=True)
        token = request('/api/auth/csrf')
        profile = request('/api/auth/me')
        print(f'Login validado: {email} ({profile["role"]})')
        if profile['role'] == 'PACIENTE':
            assert all(p['idPaciente'] == profile['idPaciente'] for p in request('/api/pacientes'))
            assert all(t['idPaciente'] == profile['idPaciente'] for t in request('/api/tratamentos'))
    request('/api/auth/logout', 'POST')
    print('Exemplos locais preparados: 6 convênios, 6 dentistas, 8 pacientes, 12 procedimentos e 10 tratamentos.')


if __name__ == '__main__':
    main()
