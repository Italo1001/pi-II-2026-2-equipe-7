from apoio import *
from selenium.webdriver.common.keys import Keys


def test_CT_001_RF01_pesquisar(driver):
    home(driver); t=known(driver); detail(driver,t)


def test_CT_002_RF02_significado_simplificado(driver):
    home(driver); detail(driver,known(driver)); text_in(driver,'article',SIMPLE)


def test_CT_003_RF03_exemplos(driver):
    home(driver); detail(driver,known(driver)); text_in(driver,'article',EXAMPLE)


def test_CT_004_RF04_organizacao_por_categoria(driver):
    home(driver); area_filter(driver)


def test_CT_005_RF05_lista(driver):
    home(driver); expected={str(t['id']) for t in records(driver)}
    assert expected and list_ids(driver)==expected
    for t in records(driver):
        text_in(driver,f'#dicionario a[href="/termo/{t["id"]}"] h3',t['nome'])


def test_CT_006_RF06_login_valido(driver):
    login(driver); assert driver.execute_script("return !!localStorage.getItem('token')")


def test_CT_007_RF07_cadastro(driver):
    writes(); login(driver); name=unique(); definition='Definição exclusiva de QA.'
    try:
        t=create_ui(driver,name,definition); home(driver); detail(driver,t); text_in(driver,'article',definition)
    finally: cleanup(driver,name)


def test_CT_008_RF08_edicao(driver):
    writes(); login(driver); name=unique()
    try:
        id_=create_fixture(driver,name,'Definição original de QA.'); go(driver,TERMS)
        fill(driver,'#admin-term-search',name)
        row=wait(driver).until(lambda b: next((r for r in b.find_elements(By.CSS_SELECTOR,'tbody tr') if r.find_element(By.CSS_SELECTOR,'th').text==name),False))
        action(driver,'Editar',row).click()
        assert visible(driver,'#term-nome').get_attribute('value')==name
        new='Definição alterada de QA.'; fill(driver,'#term-tecnica',new); action(driver,'Salvar termo').click()
        wait(driver).until(lambda b:api(b,f'/termos/{id_}')['body'].get('significado')==new)
        home(driver); detail(driver,{'nome':name,'id':id_}); text_in(driver,'article',new)
    finally: cleanup(driver,name)


def test_CT_009_RF09_exclusao(driver):
    writes(); login(driver); name=unique()
    try:
        id_=create_fixture(driver,name,'Registro descartável.'); go(driver,TERMS)
        fill(driver,'#admin-term-search',name)
        row=wait(driver).until(lambda b:next((r for r in b.find_elements(By.CSS_SELECTOR,'tbody tr') if r.find_element(By.CSS_SELECTOR,'th').text==name),False))
        action(driver,'Excluir',row).click()
        try: WebDriverWait(driver,2).until(EC.alert_is_present()).accept()
        except TimeoutException:
            buttons=driver.find_elements(By.XPATH,"//button[normalize-space()='Confirmar exclusão' or normalize-space()='Confirmar']")
            if buttons and buttons[0].is_displayed(): buttons[0].click()
        wait(driver).until(lambda b:api(b,f'/termos/{id_}')['status']==404)
        go(driver,TERMS); fill(driver,'#admin-term-search',name); text_in(driver,'[role=status]','Nenhum termo encontrado')
    finally: cleanup(driver,name)


def test_CT_010_RF10_cadastrar_categoria(driver):
    writes(); login(driver); go(driver,CATS); visible(driver,'#admin-content h1')
    name=unique(); category_management_available(driver,'Nova categoria').click()
    fill(driver,'#category-name',name); action(driver,'Salvar categoria').click()
    go(driver,CATS); text_in(driver,'#admin-content li',name)
    # Categoria descartável: versão não oferece DELETE; limpeza manual se criação passar.


def test_CT_011_RF11_busca_inexistente(driver):
    home(driver); fill(driver,'#term-search','termojuridicoinexistente987'); text_in(driver,'#buscar [role=status]','Nenhum termo encontrado')
    assert not driver.find_elements(By.CSS_SELECTOR,'#buscar a[href^="/termo/"]')


def test_CT_012_RF12_filtrar_e_remover(driver):
    home(driver); before=list_ids(driver); filtered=area_filter(driver)
    assert filtered < before, 'A área deve excluir ao menos um termo de outra área'
    click_ready(driver, lambda b: action(b,'Mostrar todos os termos')); wait(driver).until(lambda b:list_ids(b)==before)


def test_CT_013_RF13_sobre(driver):
    home(driver)
    if driver.find_elements(By.CSS_SELECTOR,'button[aria-label="Abrir menu"]') and driver.find_element(By.CSS_SELECTOR,'button[aria-label="Abrir menu"]').is_displayed():
        clickable(driver,'button[aria-label="Abrir menu"]').click()
    action(driver,'Sobre').click(); wait(driver).until(EC.url_contains('#sobre'))
    text_in(driver,'#sobre','Democratizamos o entendimento jurídico')


def test_CT_014_RF14_bloqueio_visitante(driver):
    home(driver)
    for path in (ADMIN,TERMS,FORM,CATS): protected(driver,path)


def test_CT_015_RF06_senha_incorreta(driver):
    login(driver,wrong=True); text_in(driver,'[role=alert]','E-mail ou senha incorretos.')
    assert not driver.execute_script("return localStorage.getItem('token')")
    protected(driver)


def test_CT_016_RF10_editar_categoria(driver):
    writes(); login(driver); go(driver,CATS); visible(driver,'#admin-content h1')
    category_management_available(driver,'Editar')
    name=os.getenv('QA_EDIT_CATEGORY')
    if not name or not name.startswith('QA Selenium '): pytest.skip('Informe QA_EDIT_CATEGORY com categoria descartável de QA')
    row=wait(driver).until(lambda b:next((r for r in b.find_elements(By.CSS_SELECTOR,'#admin-content li') if r.find_element(By.CSS_SELECTOR,'h2').text==name),False))
    action(driver,'Editar',row).click(); new=unique(); fill(driver,'#category-name',new); action(driver,'Salvar categoria').click()
    go(driver,CATS); text_in(driver,'#admin-content li',new)


def test_CT_017_RF10_excluir_categoria(driver):
    writes(); login(driver); go(driver,CATS); visible(driver,'#admin-content h1')
    category_management_available(driver,'Excluir')
    name=os.getenv('QA_DELETE_CATEGORY')
    if not name or not name.startswith('QA Selenium ') or name==os.getenv('QA_EDIT_CATEGORY'): pytest.skip('Informe QA_DELETE_CATEGORY com categoria descartável distinta')
    row=wait(driver).until(lambda b:next((r for r in b.find_elements(By.CSS_SELECTOR,'#admin-content li') if r.find_element(By.CSS_SELECTOR,'h2').text==name),False))
    action(driver,'Excluir',row).click()
    try: WebDriverWait(driver,2).until(EC.alert_is_present()).accept()
    except TimeoutException:
        buttons=driver.find_elements(By.XPATH,"//button[normalize-space()='Confirmar exclusão' or normalize-space()='Confirmar']")
        if buttons and buttons[0].is_displayed(): buttons[0].click()
    wait(driver).until(lambda b: all(c['nome']!=name for c in api(b,'/categorias')['body']))
    go(driver,CATS); visible(driver,'#admin-content h1'); assert name not in driver.find_element(By.CSS_SELECTOR,'#admin-content').text
