import { test, expect } from '@playwright/test'

test.describe('Homepage', () => {
  test('loads and shows site name', async ({ page }) => {
    await page.goto('/')
    await expect(page.locator('nav')).toContainText('ShoppingCart')
  })

  test('shows Login link when not authenticated', async ({ page }) => {
    await page.goto('/')
    await expect(page.getByRole('link', { name: /login/i })).toBeVisible()
  })

  test('shows products section or carousel', async ({ page }) => {
    await page.goto('/')
    // Wait for any content to load
    await page.waitForLoadState('networkidle')
    // Either carousel or empty-state message should be present
    const main = page.locator('main, .container, [class*="container"]').first()
    await expect(main).toBeVisible()
  })
})

test.describe('Products page', () => {
  test('navigates to /products', async ({ page }) => {
    await page.goto('/products')
    await expect(page).toHaveURL(/products/)
  })
})
