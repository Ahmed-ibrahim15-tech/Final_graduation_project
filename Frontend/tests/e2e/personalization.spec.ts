import { test, expect, type Page } from '@playwright/test'

async function login(page: Page) {
  await page.goto('/login')
  await page.click('button[type="submit"]')
  await expect(page).toHaveURL(/\/overview/)
}

// SPA navigation: pushes route without reloading (preserves in-memory auth)
async function navigate(page: Page, path: string) {
  await page.evaluate((p) => {
    window.history.pushState({}, '', p)
    window.dispatchEvent(new PopStateEvent('popstate'))
  }, path)
  await expect(page).toHaveURL(new RegExp(path))
}

test.describe('Personalization', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/')
    await page.evaluate(() => {
      localStorage.removeItem('of-theme')
      localStorage.removeItem('of-accent')
    })
  })

  test('topbar theme toggle switches dark/light', async ({ page }) => {
    await login(page)
    await expect(page.locator('html')).not.toHaveClass(/dark/)
    await page.click('button[aria-label="Switch to dark mode"]')
    await expect(page.locator('html')).toHaveClass(/dark/)
    await page.click('button[aria-label="Switch to light mode"]')
    await expect(page.locator('html')).not.toHaveClass(/dark/)
  })

  test('Settings dark switch toggles theme', async ({ page }) => {
    await login(page)
    await navigate(page, '/settings')
    const darkSwitch = page.locator('#dark-mode')
    await expect(darkSwitch).toHaveAttribute('aria-checked', 'false')
    await darkSwitch.click()
    await expect(page.locator('html')).toHaveClass(/dark/)
    await expect(darkSwitch).toHaveAttribute('aria-checked', 'true')
  })

  test('accent buttons recolor UI without page reload', async ({ page }) => {
    await login(page)
    await navigate(page, '/settings')
    for (const accent of ['blue', 'violet', 'copper', 'green']) {
      await page.click(`button[data-accent="${accent}"]`)
      await expect(page.locator(`button[data-accent="${accent}"]`)).toHaveAttribute('aria-pressed', 'true')
      await expect(page).toHaveURL(/\/settings/)
    }
  })

  test('reload persists theme and accent, resets auth', async ({ page }) => {
    await login(page)

    // Enable dark mode via topbar toggle
    await page.click('button[aria-label="Switch to dark mode"]')
    await expect(page.locator('html')).toHaveClass(/dark/)

    // Set accent to blue via settings
    await navigate(page, '/settings')
    await page.click('button[data-accent="blue"]')

    // Reload — auth resets, theme/accent survive
    await page.reload()
    await expect(page).toHaveURL(/\/login/)

    // Login again
    await page.click('button[type="submit"]')
    await expect(page).toHaveURL(/\/overview/)

    // Theme persisted
    await expect(page.locator('html')).toHaveClass(/dark/)

    // Accent persisted (primary CSS var should not be default green)
    const primary = await page.evaluate(() =>
      getComputedStyle(document.documentElement).getPropertyValue('--primary').trim()
    )
    expect(primary).toBeTruthy()
    expect(primary).not.toBe('#00875a')
  })

  test('reload resets in-session auth state', async ({ page }) => {
    await login(page)
    await page.reload()
    // Auth is in-session only — should redirect to login
    await expect(page).toHaveURL(/\/login/)
  })
})
