from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 900})
    
    # Capture console messages
    logs = []
    page.on('console', lambda msg: logs.append(f'[{msg.type}] {msg.text}'))
    
    # Login first
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.fill('input[placeholder*="用户名"]', 'test01')
    page.fill('input[placeholder*="密码"]', '123456')
    page.click('button:has-text("登录")')
    page.wait_for_timeout(2000)
    
    # Go to game page
    page.goto('http://localhost:9091/#/game')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(3000)
    
    # Screenshot
    page.screenshot(path='/tmp/wheel_check.png', full_page=True)
    
    # Check what prizes data looks like
    prizes_data = page.evaluate('''() => {
        const vm = document.querySelector('#app').__vue__;
        // Try to find the Game component
        function findComponent(vm) {
            if (vm.prizes !== undefined) return vm;
            for (const child of (vm.$children || [])) {
                const found = findComponent(child);
                if (found) return found;
            }
            return null;
        }
        const game = findComponent(vm);
        if (game) {
            return {
                prizes: game.prizes,
                prizesLength: game.prizes.length,
                prizeNames: game.prizes.map(p => p.name)
            };
        }
        return 'Game component not found';
    }''')
    
    print('Prizes data:', prizes_data)
    
    # Check console logs
    for log in logs:
        if 'error' in log.lower() or 'warn' in log.lower():
            print(log)
    
    browser.close()
