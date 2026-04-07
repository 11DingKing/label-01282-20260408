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
    page.wait_for_load_state('networkidle')
    
    pages_to_check = [
        ('/', 'home'),
        ('/orders', 'orders'),
        ('/favorites', 'favorites'),
        ('/cart', 'cart'),
        ('/points', 'points'),
        ('/game', 'game'),
        ('/tasks', 'tasks'),
        ('/shares', 'shares'),
        ('/user', 'user'),
        ('/messages', 'messages'),
        ('/rank', 'rank'),
        ('/seckill', 'seckill'),
        ('/category', 'category'),
    ]
    
    for path, name in pages_to_check:
        page.goto(f'http://localhost:9091/#{path}')
        page.wait_for_load_state('networkidle')
        page.wait_for_timeout(1000)
        page.screenshot(path=f'/tmp/page_{name}.png', full_page=True)
        print(f'{name}: {page.url} - done')
    
    browser.close()
