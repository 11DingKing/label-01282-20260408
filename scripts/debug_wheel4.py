from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page()
    
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    page.locator('input').nth(0).fill('test01')
    page.locator('input').nth(1).fill('123456')
    page.locator('button:has-text("登 录")').first.click()
    page.wait_for_timeout(2000)
    
    page.goto('http://localhost:9091/#/game')
    page.wait_for_timeout(4000)
    
    # Take screenshot
    page.screenshot(path='/tmp/wheel4.png', full_page=True)
    
    # Also take a cropped screenshot of just the wheel
    wheel = page.locator('.wheel-container')
    if wheel.count() > 0:
        wheel.first.screenshot(path='/tmp/wheel4_crop.png')
        print('Wheel screenshot saved')
    else:
        print('No wheel container found')
    
    print('Done')
    browser.close()
