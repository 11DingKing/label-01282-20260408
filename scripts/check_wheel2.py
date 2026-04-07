from playwright.sync_api import sync_playwright
import json

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page()
    
    # Login first
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    page.fill('input[placeholder*="用户名"]', 'test01')
    page.fill('input[type="password"]', '123456')
    page.click('button:has-text("登录")')
    page.wait_for_timeout(2000)
    
    # Navigate to game page and capture API
    responses = []
    def handle_response(response):
        if 'wheel/info' in response.url:
            try:
                responses.append(response.json())
            except:
                responses.append({'error': 'parse failed', 'status': response.status})
    
    page.on('response', handle_response)
    page.goto('http://localhost:9091/#/game')
    page.wait_for_timeout(3000)
    
    for r in responses:
        print(json.dumps(r, ensure_ascii=False, indent=2))
    
    page.screenshot(path='/tmp/wheel2.png', full_page=True)
    print('Screenshot saved to /tmp/wheel2.png')
    browser.close()
