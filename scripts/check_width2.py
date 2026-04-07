from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(viewport={'width': 1280, 'height': 900})
    
    page.goto('http://localhost:9091/#/login')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(1000)
    page.fill('input[placeholder="请输入用户名"]', 'test01')
    page.fill('input[placeholder="请输入密码"]', '123456')
    page.click('button:has-text("登 录")')
    page.wait_for_timeout(3000)
    
    # Check orders page in detail
    page.goto('http://localhost:9091/#/orders')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    
    info = page.evaluate('''() => {
        const main = document.querySelector('.main-content');
        const routerView = main ? main.children[0] : null;
        const container = routerView ? routerView.querySelector('.container') || routerView : null;
        const card = container ? container.querySelector('.card') : null;
        
        const getInfo = (el, name) => {
            if (!el) return name + ': null';
            const cs = getComputedStyle(el);
            return name + ': tag=' + el.tagName + ' class=' + el.className.substring(0, 50) + 
                ' w=' + el.offsetWidth + ' display=' + cs.display + ' maxW=' + cs.maxWidth + 
                ' width=' + cs.width + ' padding=' + cs.padding;
        };
        
        return [
            getInfo(main, 'main'),
            getInfo(routerView, 'routerView'),
            getInfo(container, 'container'),
            getInfo(card, 'card'),
        ];
    }''')
    for line in info:
        print(line)
    
    browser.close()
