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
    page.wait_for_timeout(3000)
    
    # Get prizes from Vue component
    result = page.evaluate('''() => {
        const canvas = document.querySelector('canvas');
        if (!canvas) return { error: 'no canvas' };
        let el = canvas;
        while (el) {
            if (el.__vue__) {
                const vm = el.__vue__;
                const prizes = vm.prizes || [];
                return {
                    count: prizes.length,
                    names: prizes.map(p => p ? p.name : 'NULL'),
                    hasUndefined: prizes.some(p => !p || !p.name)
                };
            }
            el = el.parentElement;
        }
        return { error: 'no vue' };
    }''')
    print('Prizes:', result)
    
    # Take screenshot of just the wheel area
    page.screenshot(path='/tmp/wheel3.png', full_page=True)
    print('Done')
    browser.close()
