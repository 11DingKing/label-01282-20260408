from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 900})
    
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    page.fill('input[placeholder="请输入用户名"]', 'test01')
    page.fill('input[placeholder="请输入密码"]', '123456')
    page.click('button:has-text("登 录")')
    page.wait_for_timeout(3000)
    
    # Check product detail page width
    page.goto('http://localhost:9091/#/product/1')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    
    # Measure widths
    widths = page.evaluate('''() => {
        const app = document.querySelector('#app');
        const main = document.querySelector('.main-content');
        const container = document.querySelector('.container');
        const detail = document.querySelector('.detail-card') || document.querySelector('.detail-main');
        return {
            viewport: window.innerWidth,
            app: app ? app.offsetWidth : 0,
            main: main ? { width: main.offsetWidth, style: getComputedStyle(main).cssText.substring(0, 200) } : null,
            container: container ? { width: container.offsetWidth, maxWidth: getComputedStyle(container).maxWidth, padding: getComputedStyle(container).padding } : null,
            detail: detail ? { width: detail.offsetWidth } : null,
        }
    }''')
    print('Widths:', widths)
    
    # Check other pages
    for path in ['/', '/orders', '/cart', '/category', '/tasks']:
        page.goto(f'http://localhost:9091/#{path}')
        page.wait_for_load_state('networkidle')
        page.wait_for_timeout(1500)
        w = page.evaluate('''() => {
            const containers = document.querySelectorAll('.container');
            const cards = document.querySelectorAll('.card');
            return {
                containers: Array.from(containers).map(c => c.offsetWidth),
                firstCard: cards[0] ? cards[0].offsetWidth : 0,
                bodyWidth: document.body.offsetWidth,
            }
        }''')
        print(f'{path}: {w}')
    
    page.screenshot(path='/tmp/page_width_check.png', full_page=True)
    browser.close()
