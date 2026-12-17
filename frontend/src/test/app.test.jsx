import { cleanup, render, screen, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App.jsx'
import { api, chf } from '../api.js'

const plan = { id: 1, name: 'Komplett', description: 'Mit Maschine', monthlyPrice: 34.9 }
const mild = { id: 1, name: 'Feierabend', origin: 'Kolumbien', intensity: 3, flavorNotes: 'Karamell', brewTip: 'Abends' }
const strong = { ...mild, id: 2, name: 'Dunkelwald', intensity: 9 }
const stats = { returnRatePercent: 42, targetPercent: 70 }
const sub = {
  accessCode: 'abc', customerName: 'Mia', email: 'm@x.ch', address: 'Weg 1', plan, coffee: mild,
  status: 'ACTIVE', deliveredCapsules: 40, returnedCapsules: 0, openCapsules: 40, bonusChf: 0,
}

function mockFetch(routes) {
  const fetchMock = vi.fn(async (url, options = {}) => {
    const [status, body] = routes[`${options.method || 'GET'} ${url}`] || [404, { detail: 'Nicht gefunden.' }]
    return { ok: status < 400, status, json: async () => body }
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

const catalog = { 'GET /api/plans': [200, [plan]], 'GET /api/coffees': [200, [mild, strong]], 'GET /api/stats': [200, stats] }
const open = (path) => render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>)

afterEach(() => { cleanup(); vi.unstubAllGlobals(); localStorage.clear() })

describe('API-Client', () => {
  it('F01 formatiert Preise', () => expect(chf(5)).toBe('CHF 5.00'))

  it('F02 gibt die Fehlermeldung vom Server weiter', async () => {
    mockFetch({ 'GET /api/x': [409, { detail: 'Konflikt' }] })
    await expect(api('/x')).rejects.toThrow('Konflikt')
  })
})

describe('Oberfläche', () => {
  it('F03 zeigt Modelle, Kaffees und Rückgabequote', async () => {
    mockFetch(catalog)
    open('/')
    expect(await screen.findByText('Dunkelwald')).toBeTruthy()
    expect(screen.getByText('42 %')).toBeTruthy()
    expect(screen.getByText('CHF 34.90 / Monat')).toBeTruthy()
  })

  it('F04 filtert Kaffees nach Stärke', async () => {
    mockFetch(catalog)
    open('/')
    await screen.findByText('Dunkelwald')
    fireEvent.change(screen.getByRole('slider'), { target: { value: '5' } })
    expect(screen.queryByText('Dunkelwald')).toBeNull()
    expect(screen.getByText('Feierabend')).toBeTruthy()
  })

  it('F05 bestellt ein Abo und zeigt den Abo-Code', async () => {
    const fetchMock = mockFetch({ ...catalog, 'POST /api/subscriptions': [201, sub] })
    const user = userEvent.setup()
    open('/bestellen?plan=1')
    await screen.findByRole('option', { name: /Feierabend/ })
    await user.selectOptions(screen.getByLabelText('Kaffee'), '1')
    await user.type(screen.getByLabelText('Name'), 'Mia')
    await user.type(screen.getByLabelText('E-Mail'), 'm@x.ch')
    await user.type(screen.getByLabelText('Lieferadresse'), 'Weg 1')
    await user.click(screen.getByRole('button', { name: /bestellen/ }))
    expect(await screen.findByText('Bestellung bestätigt')).toBeTruthy()
    expect(screen.getByText('abc')).toBeTruthy()
    const post = fetchMock.mock.calls.find(([, o]) => o?.method === 'POST')
    expect(JSON.parse(post[1].body)).toMatchObject({ planId: 1, coffeeId: 1, customerName: 'Mia' })
  })

  it('F06 erfasst eine Kapselrückgabe', async () => {
    localStorage.setItem('kapselkreis.code', 'abc')
    mockFetch({
      ...catalog,
      'GET /api/subscriptions/abc': [200, sub],
      'GET /api/subscriptions/abc/returns': [200, []],
      'POST /api/subscriptions/abc/returns': [201, { ...sub, returnedCapsules: 10, openCapsules: 30, bonusChf: 0.5 }],
    })
    const user = userEvent.setup()
    open('/abo')
    await user.click(await screen.findByRole('button', { name: 'Rückgabe erfassen' }))
    expect(await screen.findByText('Rückgabe erfasst.')).toBeTruthy()
    expect(screen.getByText('CHF 0.50')).toBeTruthy()
  })

  it('F07 zeigt eine Fehlermeldung bei unbekanntem Abo-Code', async () => {
    mockFetch(catalog)
    const user = userEvent.setup()
    open('/abo')
    await user.type(screen.getByLabelText('Abo-Code'), 'falsch')
    await user.click(screen.getByRole('button', { name: 'Abo anzeigen' }))
    expect((await screen.findByRole('alert')).textContent).toBe('Nicht gefunden.')
  })

  it('F08 verweigert den Admin-Bereich bei falschem Schlüssel', async () => {
    mockFetch({ ...catalog, 'GET /api/admin/subscriptions': [401, { detail: 'Admin-Schlüssel fehlt oder ist falsch.' }] })
    const user = userEvent.setup()
    open('/admin')
    await user.type(screen.getByLabelText('Admin-Schlüssel'), 'nein')
    await user.click(screen.getByRole('button', { name: 'Anmelden' }))
    expect((await screen.findByRole('alert')).textContent).toMatch('falsch')
  })
})
