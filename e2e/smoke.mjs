// Klickt den ganzen Ablauf durch und speichert Screenshots für die Dokumentation.
import { chromium } from 'playwright'
import { mkdirSync } from 'node:fs'

const base = process.env.BASE_URL || 'http://localhost:8080'
const key = process.env.ADMIN_KEY || 'demo-admin'
mkdirSync('screenshots', { recursive: true })

const browser = await chromium.launch()
const page = await browser.newPage({ viewport: { width: 1100, height: 800 }, deviceScaleFactor: 2 })
page.setDefaultTimeout(15000)
const shot = (name) => page.screenshot({ path: `screenshots/${name}.png`, fullPage: true })
const see = (text) => page.getByText(text).first().waitFor()

await page.goto(base)
await see('Unsere Kaffees')
await see('Barista-Tipp')
await shot('01-startseite')

await page.getByRole('link', { name: 'Abo bestellen' }).first().click()
await page.getByLabel('Abo-Modell').selectOption({ index: 2 })
await page.getByLabel('Kaffee').selectOption({ index: 1 })
await page.getByLabel('Name').fill('Mia Muster')
await page.getByLabel('E-Mail').fill('mia@example.com')
await page.getByLabel('Lieferadresse').fill('Musterweg 1, 8400 Winterthur')
await shot('02-bestellen')
await page.getByRole('button', { name: /bestellen/ }).click()
await see('Bestellung bestätigt')
await shot('03-bestaetigung')

await page.getByRole('link', { name: 'Zu meinem Abo' }).click()
await page.getByLabel('Anzahl Kapseln').fill('30')
await page.getByRole('button', { name: 'Rückgabe erfassen' }).click()
await see('Rückgabe erfasst.')
await shot('04-mein-abo')

await page.getByRole('link', { name: 'Admin' }).click()
await page.getByLabel('Admin-Schlüssel').fill(key)
await page.getByRole('button', { name: 'Anmelden' }).click()
await see('Mia Muster')
await shot('05-admin')

await browser.close()
console.log('Klick-Test erfolgreich')
