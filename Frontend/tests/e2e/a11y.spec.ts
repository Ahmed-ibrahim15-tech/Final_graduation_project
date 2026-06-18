import { test, expect, type Page } from '@playwright/test'
import AxeBuilder from '@axe-core/playwright'

async function login(page: Page) {
  await page.goto('/login')
  await page.click('button[type="submit"]')
  await expect(page).toHaveURL(/\/overview/)
}

async function navigate(page: Page, path: string) {
  await page.evaluate((p) => {
    window.history.pushState({}, '', p)
    window.dispatchEvent(new PopStateEvent('popstate'))
  }, path)
}

// Helper: run axe excluding color-contrast (custom CSS vars can't be evaluated statically)
async function checkA11y(page: Page) {
  const results = await new AxeBuilder({ page })
    .withTags(['wcag2a', 'wcag2aa'])
    .disableRules(['color-contrast'])
    .analyze()
  const critical = results.violations.filter(
    (v) => v.impact === 'critical' || v.impact === 'serious'
  )
  if (critical.length > 0) {
    console.log('A11y violations:', JSON.stringify(critical.map(v => ({ id: v.id, desc: v.description, nodes: v.nodes.length })), null, 2))
  }
  expect(critical).toHaveLength(0)
}

test.describe('Accessibility', () => {
  test('login page has no critical a11y violations', async ({ page }) => {
    await page.goto('/login')
    await checkA11y(page)
  })

  test('overview page has no critical a11y violations', async ({ page }) => {
    await login(page)
    await checkA11y(page)
  })

  test('activity page has no critical a11y violations', async ({ page }) => {
    await login(page)
    await navigate(page, '/activity')
    await expect(page).toHaveURL(/\/activity/)
    await checkA11y(page)
  })

  test('Add Transaction modal dismisses with Escape', async ({ page }) => {
    await login(page)
    await page.locator('button[aria-label="Add transaction"]').click()
    const modal = page.locator('[role="dialog"]').first()
    await expect(modal).toBeVisible()
    await page.keyboard.press('Escape')
    await expect(modal).not.toBeVisible()
  })

  test('modal has no critical a11y violations when open', async ({ page }) => {
    await login(page)
    await page.locator('button[aria-label="Add transaction"]').click()
    const modal = page.locator('[role="dialog"]').first()
    await expect(modal).toBeVisible()
    await checkA11y(page)
  })

  test('global search opens via button and closes with Escape', async ({ page }) => {
    await login(page)
    // Click the search bar button to open global search
    await page.locator('button[aria-label*="search"], button[aria-label*="Search"]').first().click()
    const searchDialog = page.locator('[role="dialog"][aria-label="Search"]')
    await expect(searchDialog).toBeVisible()
    await page.keyboard.press('Escape')
    await expect(searchDialog).not.toBeVisible()
  })

  test('topbar has accessible icon buttons', async ({ page }) => {
    await login(page)
    // Theme toggle and notifications always have aria-label
    const themeToggle = page.locator('button[aria-label*="dark mode"], button[aria-label*="light mode"]')
    await expect(themeToggle.first()).toBeVisible()
    const notifBtn = page.locator('button[aria-label="Notifications"]')
    await expect(notifBtn).toBeVisible()
  })
})
