from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page()
    
    # Login via API
    resp = page.request.post('http://localhost:8080/api/auth/login', data={
        'username': 'test01', 'password': '123456'
    })
    token = resp.json()['data']['token']
    
    # Set token in localStorage before navigating
    page.goto('http://localhost:9091/#/')
    page.wait_for_load_state('networkidle')
    page.evaluate(f'''() => {{
        localStorage.setItem('token', '{token}');
        const store = JSON.parse(localStorage.getItem('vuex') || '{{}}');
        store.token = '{token}';
        localStorage.setItem('vuex', JSON.stringify(store));
    }}''')
    
    page.goto('http://localhost:9091/#/game')
    page.wait_for_timeout(3000)
    
    # Check prizes data from Vue component
    result = page.evaluate('''() => {
        const canvasEl = document.querySelector('canvas');
        if (!canvasEl) return { error: 'no canvas found' };
        // Walk up to find Vue component
        let el = canvasEl;
        while (el) {
            if (el.__vue__) {
                const vm = el.__vue__;
                return {
                    prizes: vm.prizes || vm.$parent?.prizes,
                    prizesLength: (vm.prizes || vm.$parent?.prizes || []).length,
                    prizeNames: (vm.prizes || vm.$parent?.prizes || []).map(p => p.name)
                };
            }
            el = el.parentElement;
        }
        return { error: 'no vue instance' };
    }''')
    print('Vue data:', result)
    
    page.screenshot(path='/tmp/wheel_debug.png', full_page=True)
    print('Screenshot: /tmp/wheel_debug.png')
    browser.close()
