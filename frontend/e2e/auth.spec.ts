import { test, expect } from '@playwright/test'

const UNIQUE_USER = `e2euser_${Date.now()}`
const PASSWORD    = 'Password1!'

test.describe('Auth flow', () => {
  test('register then login', async ({ page }) => {
    // Register
    await page.goto('/register')
    await page.getByLabel(/username/i).fill(UNIQUE_USER)
    await page.getByLabel(/^password/i).fill(PASSWORD)
    await page.getByLabel(/email/i).fill(`${UNIQUE_USER}@test.com`)
    await page.getByLabel(/first name/i).fill('E2E')
    await page.getByLabel(/last name/i).fill('User')
    await page.getByRole('button', { name: /register/i }).click()
    // Should redirect to login or home after register
    await page.waitForURL(/\/(login|)$/, { timeout: 10_000 })

    // Login
    await page.goto('/login')
    await page.getByLabel(/username/i).fill(UNIQUE_USER)
    await page.getByLabel(/^password/i).fill(PASSWORD)
    await page.getByRole('button', { name: /login|sign in/i }).click()

    // After login, Logout button should appear
    await expect(page.getByRole('button', { name: /logout/i })).toBeVisible({ timeout: 10_000 })
  })

  test('login with wrong credentials shows error', async ({ page }) => {
    await page.goto('/login')
    await page.getByLabel(/username/i).fill('wronguser')
    await page.getByLabel(/^password/i).fill('wrongpassword')
    await page.getByRole('button', { name: /login|sign in/i }).click()
    await expect(page.getByText(/invalid|incorrect|unauthorized/i)).toBeVisible({ timeout: 8_000 })
  })
})
