from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page()
    page.goto('http://localhost:3001/')
    page.wait_for_load_state('networkidle')
    page.screenshot(path='/Users/kris/Documents/code/trae/iot/login_page.png', full_page=True)
    print("Screenshot saved to login_page.png")
    
    content = page.content()
    print("Page title:", page.title())
    
    browser.close()
