from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 900})
    
    # Login
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.fill('input[placeholder="请输入用户名"]', 'test01')
    page.fill('input[placeholder="请输入密码"]', '123456')
    page.click('button:has-text("登 录")')
    page.wait_for_timeout(2000)
    
    # Screenshot just the main content area (skip header)
    pages = ['/orders', '/favorites', '/points', '/tasks', '/messages', '/user', '/game']
    for path in pages:
        page.goto(f'http://localhost:9091/#{path}')
        page.wait_for_load_state('networkidle')
        page.wait_for_timeout(1500)
        # Scroll down past header
        page.evaluate('window.scrollTo(0, 0)')
        page.screenshot(path=f'/tmp/content{path.replace("/","_")}.png', full_page=False, clip={'x': 0, 'y': 170, 'width': 1280, 'height': 730})
    
    browser.close()
