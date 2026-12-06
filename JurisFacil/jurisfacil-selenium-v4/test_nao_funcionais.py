import time
from apoio import *


def test_NF_001_RNF01_elementos_operaveis(driver):
    home(driver); t=known(driver); field=clickable(driver,'#term-search')
    assert field.is_enabled(); detail(driver,t)
    action(driver,'Voltar ao dicionário').click(); visible(driver,'#term-search')


def check_viewport(driver,width,height):
    driver.set_window_size(width,height); home(driver); t=known(driver)
    assert driver.execute_script('return document.documentElement.scrollWidth <= window.innerWidth + 1'), 'Rolagem horizontal da página'
    e=clickable(driver,'#term-search'); assert driver.execute_script('const r=arguments[0].getBoundingClientRect();return r.left>=0 && r.right<=innerWidth+1',e)
    detail(driver,t); assert driver.execute_script('return document.documentElement.scrollWidth <= window.innerWidth + 1')


def test_NF_002_RNF02_desktop(driver): check_viewport(driver,1440,900)
def test_NF_003_RNF02_tablet(driver): check_viewport(driver,768,1024)
def test_NF_004_RNF02_celular(driver): check_viewport(driver,390,844)


def test_NF_005_RNF03_tempo_pesquisa(driver):
    home(driver); t=known(driver); limit=float(os.getenv('QA_SEARCH_MAX_SECONDS','2'))
    times=[]
    for _ in range(3):
        field=visible(driver,'#term-search'); field.clear()
        start=time.perf_counter(); field.send_keys(t['nome']); clickable(driver,f'#buscar a[href="/termo/{t["id"]}"]'); times.append(time.perf_counter()-start)
    print('Tempos (s):',times,'limite:',limit); assert max(times)<=limit


def test_NF_006_RNF05_consistencia_de_dados(driver):
    writes(); login(driver); name=unique(); value='Definição QA com acentuação: ação, ônus e proteção.'
    try:
        id_=create_fixture(driver,name,value); t={'id':id_,'nome':name}
        home(driver); detail(driver,t); text_in(driver,'article',value)
        driver.refresh(); text_in(driver,'article',value)
    finally: cleanup(driver,name)


def test_NF_007_RNF07_compatibilidade_navegador(driver):
    # Execute com --browser chrome, firefox e edge; cada execução é independente.
    print('Navegador:',driver.capabilities.get('browserName'),driver.capabilities.get('browserVersion'))
    home(driver); detail(driver,known(driver)); action(driver,'Voltar ao dicionário').click(); visible(driver,'#term-search')


def test_NF_008_RNF08_persistencia_observavel(driver):
    writes(); login(driver); name=unique(); value='Persistência de registro QA.'
    try:
        id_=create_fixture(driver,name,value); t={'id':id_,'nome':name}
        driver.delete_all_cookies(); driver.execute_script('localStorage.clear();sessionStorage.clear()'); go(driver,'/')
        visible(driver,'#term-search'); detail(driver,t); text_in(driver,'article',value)
    finally: cleanup(driver,name)


def test_NF_009_RNF11_protecao_rotas(driver):
    home(driver)
    for path in (ADMIN,TERMS,FORM,CATS,ADMIN+'/areas'): protected(driver,path)


def test_NF_010_RNF11_logout(driver):
    login(driver)
    assert driver.execute_script("return !!localStorage.getItem('token')")
    click_ready(driver, lambda b: action(b,'Sair da conta',visible(b,'aside')))
    wait(driver).until(EC.url_contains(LOGIN), 'Logout não redirecionou para o login')
    visible(driver,'#admin-password')
    assert not driver.execute_script("return localStorage.getItem('token')")
    for path in (ADMIN,TERMS,FORM,CATS): protected(driver,path)
