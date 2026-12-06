import os
from pathlib import Path
import pytest
from selenium import webdriver
from selenium.webdriver.chrome.service import Service
from selenium.webdriver.support.ui import WebDriverWait


def pytest_addoption(parser):
    parser.addoption(
        '--browser',
        choices=['chrome', 'firefox', 'edge'],
        default='chrome'
    )
    parser.addoption('--headless', action='store_true')


@pytest.fixture
def driver(request):
    name = request.config.getoption('--browser')

    options = {
        'chrome': webdriver.ChromeOptions,
        'firefox': webdriver.FirefoxOptions,
        'edge': webdriver.EdgeOptions
    }[name]()

    # Desabilitar alertas do gerenciador de senhas do Chrome
    if name == 'chrome':
        options.add_experimental_option("prefs", {
            "credentials_enable_service": False,
            "profile.password_manager_enabled": False,
            "profile.password_manager_leak_detection": False
        })

    # Configurar execução sem interface gráfica
    if request.config.getoption('--headless'):
        options.add_argument(
            '-headless' if name == 'firefox' else '--headless=new'
        )

    # Inicializar o navegador
    if name == 'chrome':

        # Utilizar o ChromeDriver diretamente
        caminho_driver = Path.home() / (
            ".cache/selenium/chromedriver/win64/"
            "158.0.8127.88/chromedriver.exe"
        )

        # Verificar se o ChromeDriver existe
        if not caminho_driver.is_file():
            pytest.fail(
                f"ChromeDriver não encontrado: {caminho_driver}"
            )

        service = Service(executable_path=str(caminho_driver))

        browser = webdriver.Chrome(
            service=service,
            options=options
        )

    elif name == 'firefox':
        browser = webdriver.Firefox(options=options)

    else:
        browser = webdriver.Edge(options=options)

    browser.set_window_size(1440, 1000)
    browser.set_page_load_timeout(45)
    browser.set_script_timeout(20)

    yield browser

    browser.quit()


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    result = yield
    report = result.get_result()

    if report.failed and report.when in ('call', 'setup'):
        browser = item.funcargs.get('driver')

        if browser:
            try:
                path = Path('evidencias') / (
                    item.name.replace('[', '_').replace(']', '') + '.png'
                )

                path.parent.mkdir(exist_ok=True)
                browser.save_screenshot(str(path))

                try:
                    from pytest_html import extras

                    report.extras = getattr(report, 'extras', []) + [
                        extras.png(browser.get_screenshot_as_base64())
                    ]

                except ImportError:
                    pass

            except Exception:
                pass
