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
    
    # Check tasks page for errors
    page.goto('http://localhost:9091/#/tasks')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    
    # Check if there are any visible errors
    errors = page.locator('.el-message--error').all()
    print(f'Tasks page errors: {len(errors)}')
    
    # Check content
    task_items = page.locator('.task-item').all()
    print(f'Task items: {len(task_items)}')
    
    empty = page.locator('.el-empty').all()
    print(f'Empty states: {len(empty)}')
    
    # Check messages page
    page.goto('http://localhost:9091/#/messages')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    msg_items = page.locator('.msg-item').all()
    print(f'Message items: {len(msg_items)}')
    
    # Check orders page
    page.goto('http://localhost:9091/#/orders')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    order_cards = page.locator('.order-card').all()
    print(f'Order cards: {len(order_cards)}')
    
    # Check seckill page
    page.goto('http://localhost:9091/#/seckill')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    seckill_cards = page.locator('.seckill-card').all()
    print(f'Seckill cards: {len(seckill_cards)}')
    
    # Check shares page
    page.goto('http://localhost:9091/#/shares')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    share_items = page.locator('.share-item').all()
    print(f'Share items: {len(share_items)}')
    
    # Check rank page
    page.goto('http://localhost:9091/#/rank')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    rank_items = page.locator('.rank-item').all()
    print(f'Rank items: {len(rank_items)}')
    
    # Check category page
    page.goto('http://localhost:9091/#/category')
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(2000)
    product_cards = page.locator('.product-card').all()
    print(f'Category product cards: {len(product_cards)}')
    
    browser.close()
    print('Done')
