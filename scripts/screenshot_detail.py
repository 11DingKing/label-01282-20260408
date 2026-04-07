from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 800})
    
    # Login first
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.fill('input[placeholder="请输入用户名"]', 'test01')
    page.fill('input[placeholder="请输入密码"]', '123456')
    page.click('button:has-text("登 录")')
    page.wait_for_timeout(2000)
    
    # Check each page content
    pages = ['/orders', '/favorites', '/cart', '/points', '/game', '/tasks', '/messages', '/user']
    for path in pages:
        page.goto(f'http://localhost:9091/#{path}')
        page.wait_for_load_state('networkidle')
        page.wait_for_timeout(1500)
        # Get page title/heading
        h2 = page.locator('h2').first
        title = h2.text_content() if h2.count() > 0 else 'NO H2'
        # Check if there's an empty state
        empty = page.locator('.el-empty').count()
        # Check visible content
        body_text = page.locator('.container').first.text_content()[:200] if page.locator('.container').count() > 0 else 'NO CONTAINER'
        print(f'{path}: title="{title}", empty={empty}, content="{body_text[:100]}..."')
        page.screenshot(path=f'/tmp/detail{path.replace("/","_")}.png', full_page=False)
    
    browser.close()
