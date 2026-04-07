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
    
    page.goto('http://localhost:9091/#/game')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    
    # Clip just the wheel area
    wheel = page.locator('.wheel-container')
    if wheel.count() > 0:
        wheel.screenshot(path='/tmp/wheel_close.png')
        print('Wheel screenshot saved')
    
    page.screenshot(path='/tmp/page_game_fix.png', full_page=True)
    print('Full page screenshot saved')
    
    browser.close()
