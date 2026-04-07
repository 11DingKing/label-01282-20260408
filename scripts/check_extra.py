from playwright.sync_api import sync_playwright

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
    
    extra_pages = [
        ('/help', 'help'),
        ('/address', 'address'),
        ('/search?q=手机', 'search'),
    ]
    
    for path, name in extra_pages:
        page.goto(f'http://localhost:9091/#{path}')
        page.wait_for_load_state('networkidle')
        page.wait_for_timeout(2000)
        page.screenshot(path=f'/tmp/page_{name}.png', full_page=True)
        print(f'Screenshot: {name}')
    
    # Check product detail
    page.goto('http://localhost:9091/#/product/1')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    page.screenshot(path='/tmp/page_product_detail.png', full_page=True)
    print('Screenshot: product_detail')
    
    browser.close()
    print('Done')
