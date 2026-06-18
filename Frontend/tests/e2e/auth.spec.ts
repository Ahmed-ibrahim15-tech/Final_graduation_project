import { test, expect, type Page } from '@playwright/test'

// SPA navigation: pushes route without reloading (preserves in-memory auth)
async function navigate(page: Page, path: string) {
  await page.evaluate((p) => {
    window.history.pushState({}, '', p)
    window.dispatchEvent(new PopStateEvent('popstate'))
  }, path)
}

test.describe('Auth routing', () => {
  test('fresh load at / redirects to /login', async ({ page }) => {
    await page.goto('/')
    await expect(page).toHaveURL(/\/login/)
  })

  test('toggle login to signup and back', async ({ page }) => {
    await page.goto('/login')
    await page.click('text=Create account')
    await expect(page).toHaveURL(/\/signup/)
    await page.click('text=Sign in')
    await expect(page).toHaveURL(/\/login/)
  })

  test('submit login navigates to /overview', async ({ page }) => {
    await page.goto('/login')
    await page.click('button[type="submit"]')
    await expect(page).toHaveURL(/\/overview/)
  })

  test('unauthenticated deep-link redirects to /login', async ({ page }) => {
    await page.goto('/overview')
    await expect(page).toHaveURL(/\/login/)
  })

  test('Settings Log out navigates to /login', async ({ page }) => {
    await page.goto('/login')
    await page.click('button[type="submit"]')
    await expect(page).toHaveURL(/\/overview/)
    // Use SPA navigation to preserve in-memory auth state
    await navigate(page, '/settings')
    await expect(page).toHaveURL(/\/settings/)
    await page.click('button:has-text("Log out")')
    await expect(page).toHaveURL(/\/login/)
  })
})
