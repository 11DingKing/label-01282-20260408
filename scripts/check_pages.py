from playwright.sync_api import sync_playwright

pages = [
    ('/', 'home'),
    ('/orders', 'orders'),
    ('/cart', 'cart'),
    ('/points', 'points'),
    ('/game', 'game'),
    ('/tasks', 'tasks'),
    ('/messages', 'messages'),
    ('/user', 'user'),
    ('/shares', 'shares'),
    ('/seckill', 'seckill'),
    ('/rank', 'rank'),
    ('/category', 'category'),
    ('/favorites', 'favorites'),
]

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 900})
    
    # Login
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    page.fill('input[placeholder="请输入用户名"]', 'test01')
    page.fill('input[placeholder="请输入密码"]', '123456')
    page.click('button:has-text("登 录")')
    page.wait_for_timeout(3000)
    print('URL after login:', page.url)
    
    for path, name in pages:
        page.goto(f'http://localhost:9091/#{path}')
        page.wait_for_load_state('networkidle')
        page.wait_for_timeout(2000)
        page.screenshot(path=f'/tmp/page_{name}.png', full_page=True)
        print(f'Screenshot: {name}')
    
    browser.close()
    print('Done')
