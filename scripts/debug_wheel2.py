from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page()
    
    # Go to login page
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    
    # Fill login form
    inputs = page.locator('input').all()
    print(f'Found {len(inputs)} inputs')
    for i, inp in enumerate(inputs):
        print(f'  Input {i}: type={inp.get_attribute("type")}, placeholder={inp.get_attribute("placeholder")}')
    
    page.screenshot(path='/tmp/login_page.png')
    print('Login screenshot: /tmp/login_page.png')
    
    # Try to login
    if len(inputs) >= 2:
        inputs[0].fill('test01')
        inputs[1].fill('123456')
        page.wait_for_timeout(500)
        btns = page.locator('button').all()
        print(f'Found {len(btns)} buttons')
        for b in btns:
            print(f'  Button: {b.text_content()}')
        if btns:
            btns[0].click()
            page.wait_for_timeout(3000)
    
    # Navigate to game
    page.goto('http://localhost:9091/#/game')
    page.wait_for_timeout(3000)
    
    # Check what's on the page
    html = page.locator('.container').inner_html()
    has_canvas = 'canvas' in html.lower()
    print(f'Has canvas: {has_canvas}')
    print(f'Page URL: {page.url}')
    
    page.screenshot(path='/tmp/wheel_debug2.png', full_page=True)
    print('Game screenshot: /tmp/wheel_debug2.png')
    browser.close()
