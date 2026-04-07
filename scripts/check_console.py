from playwright.sync_api import sync_playwright

errors = []

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 900})
    
    page.on('console', lambda msg: errors.append(f'[{msg.type}] {msg.text}') if msg.type == 'error' else None)
    
    # Login
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    page.fill('input[placeholder="请输入用户名"]', 'test01')
    page.fill('input[placeholder="请输入密码"]', '123456')
    page.click('button:has-text("登 录")')
    page.wait_for_timeout(3000)
    
    pages = ['/', '/orders', '/cart', '/points', '/game', '/tasks', '/messages', '/user', '/shares', '/seckill', '/rank', '/category', '/favorites']
    
    for path in pages:
        errors.clear()
        page.goto(f'http://localhost:9091/#{path}')
        page.wait_for_load_state('networkidle')
        page.wait_for_timeout(2000)
        if errors:
            print(f'{path}: {len(errors)} errors')
            for e in errors[:3]:
                print(f'  {e[:200]}')
        else:
            print(f'{path}: OK')
    
    browser.close()
