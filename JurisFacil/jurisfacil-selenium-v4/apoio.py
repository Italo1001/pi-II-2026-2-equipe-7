import os
from uuid import uuid4
import pytest
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait, Select
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import TimeoutException, ElementClickInterceptedException, StaleElementReferenceException

BASE = os.getenv('QA_BASE_URL', 'http://localhost').rstrip('/')
API = os.getenv('QA_API_URL', BASE + '/api').rstrip('/')
LOGIN = '/admin/login'
ADMIN = '/admin/previa'
TERMS = ADMIN + '/termos'
FORM = TERMS + '/novo'
CATS = ADMIN + '/categorias'
KNOWN = os.getenv('QA_TERM', 'Dano Moral')
SIMPLE = os.getenv('QA_SIMPLE', 'É um prejuízo causado a aspectos como honra, imagem ou dignidade de uma pessoa.')
EXAMPLE = os.getenv('QA_EXAMPLE', 'Uma pessoa pode buscar indenização quando sofre um dano moral comprovado em determinadas situações.')
TIMEOUT = 12


def wait(d): return WebDriverWait(d, TIMEOUT)
def go(d, path): d.get(BASE + path)
def visible(d, css): return wait(d).until(EC.visibility_of_element_located((By.CSS_SELECTOR, css)))
def clickable(d, css): return wait(d).until(EC.element_to_be_clickable((By.CSS_SELECTOR, css)))
def fill(d, css, value):
    e = clickable(d, css); e.clear(); e.send_keys(value)
    return e

def text_in(d, css, text):
    wait(d).until(lambda b: any(e.is_displayed() and text in e.text for e in b.find_elements(By.CSS_SELECTOR, css)), f'Texto esperado: {text}')

def action(d, label, scope=None):
    # Busca controles visíveis por texto ou nome acessível; ausência é falha.
    def find(b):
        root = scope or b
        for e in root.find_elements(By.CSS_SELECTOR, 'button, a, [role=button]'):
            if e.is_displayed() and e.is_enabled() and (e.text.strip().casefold() == label.casefold() or (e.get_attribute('aria-label') or '').casefold() == label.casefold()):
                return e
        return False
    return wait(d).until(find, f'Controle não encontrado: {label}')

def click_ready(d, locate):
    # A página usa scroll-behavior: smooth. Rolagem instantânea evita clicar
    # enquanto o cartão ainda está se deslocando, inclusive no carrossel.
    def attempt(b):
        try:
            e = locate(b)
            if not e or not e.is_displayed() or not e.is_enabled():
                return False
            b.execute_script("arguments[0].scrollIntoView({behavior:'instant',block:'center',inline:'center'})", e)
            ready = b.execute_script("""
                const e=arguments[0], r=e.getBoundingClientRect();
                const l=Math.max(0,r.left), t=Math.max(0,r.top);
                const rr=Math.min(innerWidth,r.right), bb=Math.min(innerHeight,r.bottom);
                if(rr<=l || bb<=t) return false;
                const hit=document.elementFromPoint((l+rr)/2,(t+bb)/2);
                return hit===e || e.contains(hit);
            """,e)
            if not ready: return False
            e.click()
            return True
        except (ElementClickInterceptedException, StaleElementReferenceException):
            return False
    wait(d).until(attempt, 'Não foi possível clicar no controle visível sem interceptação')


def home(d):
    go(d, '/'); visible(d, '#term-search'); visible(d, '#dicionario a[href^="/termo/"]')

def api(d, path, method='GET', data=None, auth=False):
    # API apenas como oráculo de dados e preparação/limpeza; a ação sob teste é pela UI.
    return d.execute_async_script('''
      const [url,method,data,auth,done] = arguments;
      const headers = {Accept:'application/json'};
      if(data !== null) headers['Content-Type']='application/json';
      if(auth) headers.Authorization='Bearer '+localStorage.getItem('token');
      fetch(url,{method,headers,body:data===null?undefined:JSON.stringify(data)})
        .then(async r=>{const t=await r.text();let body;try{body=JSON.parse(t)}catch{body=t}done({status:r.status,body});})
        .catch(e=>done({status:0,body:String(e)}));
    ''', API+path,method,data,auth)

def records(d):
    r=api(d,'/termos'); assert r['status']==200 and isinstance(r['body'],list), 'API de termos indisponível ou inválida'
    return r['body']

def known(d):
    t=next((t for t in records(d) if t['nome'].casefold()==KNOWN.casefold()),None)
    if not t: pytest.skip('Pré-condição: termo QA_TERM não cadastrado')
    return t

def search(d, name, term_id):
    fill(d,'#term-search',name)
    e=clickable(d,f'#buscar a[href="/termo/{term_id}"]')
    d.execute_script("arguments[0].scrollIntoView({block:'center'})",e)
    return e

def detail(d, term):
    search(d,term['nome'],term['id']).click()
    text_in(d,'article h1',term['nome'])

def credentials():
    email,pw=os.getenv('QA_ADMIN_EMAIL'),os.getenv('QA_ADMIN_PASSWORD')
    if not email or not pw: pytest.skip('Pré-condição: configure QA_ADMIN_EMAIL e QA_ADMIN_PASSWORD')
    return email,pw

def login(d, destination=ADMIN, wrong=False):
    email,pw=credentials(); go(d, LOGIN if destination==ADMIN else destination)
    fill(d,'#admin-email',email); fill(d,'#admin-password',pw+'-incorreta-'+uuid4().hex if wrong else pw)
    clickable(d,'section[aria-labelledby="login-title"] form button[type=submit]').click()
    if not wrong:
        wait(d).until(EC.url_contains(destination)); visible(d,'nav[aria-label="Menu administrativo"]')

def protected(d, path=FORM):
    go(d,path); wait(d).until(EC.url_contains(LOGIN)); visible(d,'#admin-password')
    assert not d.find_elements(By.CSS_SELECTOR,'#admin-content, #term-nome')

def writes():
    if os.getenv('QA_ALLOW_WRITE')!='1': pytest.skip('Escrita desativada: use QA_ALLOW_WRITE=1 somente em banco descartável')

def unique(): return 'QA Selenium '+uuid4().hex[:12]

def options(d):
    a,c=api(d,'/areas'),api(d,'/categorias')
    assert a['status']==c['status']==200
    if not a['body'] or not c['body']: pytest.skip('Pré-condição: área e categoria cadastradas')
    return a['body'][0]['id'],c['body'][0]['id']

def cleanup(d, name):
    # Nunca remove termos reais; apenas o nome aleatório gerado pela suíte.
    assert name.startswith('QA Selenium ')
    if not d.execute_script("return localStorage.getItem('token')"):
        login(d)
    for t in records(d):
        if t['nome']==name:
            r=api(d,f"/termos/{t['id']}",'DELETE',auth=True)
            assert r['status'] in (204,404), 'Falha na limpeza de '+name

def create_ui(d,name,definition):
    go(d,FORM); visible(d,'#term-nome'); area,cat=options(d)
    fill(d,'#term-nome',name); fill(d,'#term-tecnica',definition)
    Select(clickable(d,'#term-area')).select_by_value(str(area))
    Select(clickable(d,'#term-category')).select_by_value(str(cat))
    action(d,'Salvar termo').click()
    text_in(d,'[role=status]','Termo cadastrado com sucesso!')
    t=next((t for t in records(d) if t['nome']==name),None)
    assert t and t['significado']==definition, 'Cadastro não persistiu com os dados informados'
    return t

def create_fixture(d,name,definition):
    area,cat=options(d)
    r=api(d,'/termos','POST',{'termo':name,'significado':definition,'categoriaId':cat,'areaId':area},True)
    if r['status']!=201: pytest.skip(f'Pré-condição bloqueada: criação do termo descartável retornou HTTP {r["status"]}')
    return r['body']['id']

def list_ids(d):
    return {e.get_attribute('href').split('/')[-1] for e in d.find_elements(By.CSS_SELECTOR,'#dicionario a[href^="/termo/"]') if e.is_displayed()}

def area_filter(d):
    # Categorias públicas = áreas do Direito; categorias administrativas são distintas.
    terms = records(d)
    groups = {}
    for t in terms:
        groups.setdefault(t.get('area') or 'Área não informada', set()).add(str(t['id']))
    if len(groups) < 2: pytest.skip('Pré-condição: termos em pelo menos duas áreas do Direito')
    visible(d, '#areas h2')
    name = sorted(groups)[0]
    def find(b):
        for e in b.find_elements(By.CSS_SELECTOR, '#areas a[href="#dicionario"]'):
            if e.is_displayed() and e.find_element(By.CSS_SELECTOR, 'h3').text.strip() == name:
                return e
        return False
    wait(d).until(find, f'Área do Direito não encontrada: {name}')
    click_ready(d, find)
    text_in(d, '[role=status]', f'Filtrando: {name}.')
    ids = groups[name]
    wait(d).until(lambda b: list_ids(b) == ids, f'Filtro não corresponde à área {name}')
    return ids


def category_management_available(d, label):
    # Verifica a existência de controles sem alterar registros reais.
    visible(d, '#admin-content li h2')
    def find(b):
        for e in b.find_elements(By.CSS_SELECTOR, '#admin-content button, #admin-content a, #admin-content [role=button]'):
            if e.is_displayed() and (e.text.strip().casefold() == label.casefold() or (e.get_attribute('aria-label') or '').casefold() == label.casefold()):
                return e
        return False
    try:
        return wait(d).until(find)
    except TimeoutException:
        pytest.fail(f'RF10: controle administrativo {label!r} indisponível na interface de categorias.')
