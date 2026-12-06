import os
from pathlib import Path
import pytest
from selenium import webdriver
from selenium.webdriver.support.ui import WebDriverWait


def pytest_addoption(parser):
    parser.addoption('--browser', choices=['chrome','firefox','edge'], default='chrome')
    parser.addoption('--headless', action='store_true')


@pytest.fixture
def driver(request):
    name = request.config.getoption('--browser')
    options = {'chrome': webdriver.ChromeOptions, 'firefox': webdriver.FirefoxOptions,
               'edge': webdriver.EdgeOptions}[name]()
    if request.config.getoption('--headless'):
        options.add_argument('-headless' if name == 'firefox' else '--headless=new')
    browser = {'chrome': webdriver.Chrome, 'firefox': webdriver.Firefox,
               'edge': webdriver.Edge}[name](options=options)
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
                path = Path('evidencias') / (item.name.replace('[','_').replace(']','') + '.png')
                path.parent.mkdir(exist_ok=True)
                browser.save_screenshot(str(path))
                try:
                    from pytest_html import extras
                    report.extras = getattr(report, 'extras', []) + [extras.png(browser.get_screenshot_as_base64())]
                except ImportError:
                    pass
            except Exception:
                pass
