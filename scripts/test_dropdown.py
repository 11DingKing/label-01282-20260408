from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 800})
    
    # Go to home page
    page.goto('http://localhost:9091/')
    page.wait_for_load_state('networkidle')
    page.screenshot(path='/tmp/home.png', full_page=False)
    
    # Hover over "我的积分商城" to open dropdown
    page.hover('text=我的积分商城')
    page.wait_for_timeout(500)
    page.screenshot(path='/tmp/dropdown_open.png', full_page=False)
    
    # Click "已买到的宝贝"
    page.click('text=已买到的宝贝')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    
    # Check current URL
    print(f"After clicking '已买到的宝贝': {page.url}")
    page.screenshot(path='/tmp/after_click_orders.png', full_page=False)
    
    # Go back and try another item
    page.goto('http://localhost:9091/')
    page.wait_for_load_state('networkidle')
    page.hover('text=我的积分商城')
    page.wait_for_timeout(500)
    
    # Click "积分中心"
    page.click('text=积分中心')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    print(f"After clicking '积分中心': {page.url}")
    page.screenshot(path='/tmp/after_click_points.png', full_page=False)
    
    # Go back and try "积分乐园"
    page.goto('http://localhost:9091/')
    page.wait_for_load_state('networkidle')
    page.hover('text=我的积分商城')
    page.wait_for_timeout(500)
    page.click('text=积分乐园')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    print(f"After clicking '积分乐园': {page.url}")
    page.screenshot(path='/tmp/after_click_game.png', full_page=False)
    
    browser.close()
