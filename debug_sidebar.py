# -*- coding: utf-8 -*-
from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=False)
    page = browser.new_page()
    
    # Visit local dev server
    page.goto('http://localhost:3001')
    
    # Wait for page to load
    page.wait_for_load_state('networkidle')
    
    # Take screenshot
    page.screenshot(path='/tmp/sidebar-debug.png', full_page=True)
    
    # Check aside element
    aside = page.locator('aside').first
    print(f"Aside exists: {aside.count() > 0}")
    
    # Check menu items
    menu_items = page.locator('nav a').all()
    print(f"Menu items count: {len(menu_items)}")
    
    # Check icons
    icons = page.locator('nav a svg').all()
    print(f"Icons count: {len(icons)}")
    
    # Check each menu item
    for i, item in enumerate(menu_items):
        text = item.inner_text()
        has_svg = item.locator('svg').count() > 0
        print(f"Menu item {i+1}: text='{text}', hasSVG={has_svg}")
    
    # Check console errors
    page.on('console', lambda msg: print(f"Console [{msg.type}]: {msg.text}"))
    
    # Wait
    page.wait_for_timeout(5000)
    
    browser.close()
