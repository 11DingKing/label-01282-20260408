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
    print(f"After login: {page.url}")
    
    # Now test dropdown items
    items = ['已买到的宝贝', '我的收藏', '购物车', '积分中心', '积分乐园', '任务中心', '晒单广场', '个人中心']
    
    for item in items:
        page.goto('http://localhost:9091/')
        page.wait_for_load_state('networkidle')
        page.hover('text=我的积分商城')
        page.wait_for_timeout(500)
        page.click(f'text={item}')
        page.wait_for_timeout(1500)
        print(f"'{item}' -> {page.url}")
    
    browser.close()
