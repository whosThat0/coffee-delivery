import { useEffect, useState } from 'react'
import { api, chf } from '../api.js'
import { loadCode, saveCode } from '../storage.js'

const STATUS = { ACTIVE: 'Aktiv', PAUSED: 'Pausiert', CANCELLED: 'Gekündigt' }

export default function MySubscription() {
  const [code, setCode] = useState(loadCode)
  const [sub, setSub] = useState(null)
  const [returns, setReturns] = useState([])
  const [plans, setPlans] = useState([])
  const [coffees, setCoffees] = useState([])
  const [form, setForm] = useState(null)
  const [quantity, setQuantity] = useState(10)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  function show(s) {
    setSub(s)
    setForm({ planId: s.plan.id, coffeeId: s.coffee.id, address: s.address, status: s.status })
  }

  async function run(action, success = '') {
    setError('')
    setMessage('')
    try {
      await action()
      setMessage(success)
    } catch (e) {
      setError(e.message)
    }
  }

  const load = (value) => run(async () => {
    const id = encodeURIComponent(value.trim())
    const [s, r, p, c] = await Promise.all([
      api(`/subscriptions/${id}`), api(`/subscriptions/${id}/returns`), api('/plans'), api('/coffees'),
    ])
    setReturns(r); setPlans(p); setCoffees(c); show(s); saveCode(s.accessCode)
  })

  useEffect(() => { if (code) load(code) }, [])

  const path = sub && `/subscriptions/${sub.accessCode}`

  const save = (event) => {
    event.preventDefault()
    run(async () => show(await api(path, {
      method: 'PUT',
      body: { ...form, planId: Number(form.planId), coffeeId: Number(form.coffeeId) },
    })), 'Änderungen gespeichert.')
  }

  const giveBack = (event) => {
    event.preventDefault()
    run(async () => {
      show(await api(`${path}/returns`, { method: 'POST', body: { quantity: Number(quantity) } }))
      setReturns(await api(`${path}/returns`))
    }, 'Rückgabe erfasst.')
  }

  const remove = () => {
    if (!window.confirm('Abo und alle Daten endgültig löschen?')) return
    run(async () => {
      await api(path, { method: 'DELETE' })
      saveCode('')
      setSub(null)
      setCode('')
    }, 'Abo und Daten gelöscht.')
  }

  const change = (name) => (e) => setForm({ ...form, [name]: e.target.value })

  return (
    <>
      <h1>Mein Abo</h1>
      {error && <p className="error" role="alert">{error}</p>}
      {message && <p className="success" role="status">{message}</p>}

      {!sub && (
        <form onSubmit={(e) => { e.preventDefault(); load(code) }}>
          <label>Abo-Code <input value={code} required onChange={(e) => setCode(e.target.value)} /></label>
          <button>Abo anzeigen</button>
        </form>
      )}

      {sub && (
        <>
          <p>{sub.customerName} · <strong>{STATUS[sub.status]}</strong> · {sub.plan.name}, {sub.coffee.name}</p>
          <p>Abo-Code: <code>{sub.accessCode}</code></p>
          <div className="grid">
            <article><h3>{sub.deliveredCapsules}</h3><p>geliefert</p></article>
            <article><h3>{sub.returnedCapsules}</h3><p>zurückgegeben</p></article>
            <article><h3>{sub.openCapsules}</h3><p>noch offen</p></article>
            <article><h3>{chf(sub.bonusChf)}</h3><p>Rückgabe-Bonus</p></article>
          </div>

          <div className="subscription-layout">
            <section className="subscription-returns">
              <form onSubmit={giveBack}>
                <h2>Kapseln zurückgeben</h2>
                <label>Anzahl Kapseln
                  <input type="number" min="1" max="1000" required value={quantity} onChange={(e) => setQuantity(e.target.value)} />
                </label>
                <button>Rückgabe erfassen</button>
              </form>
              {returns.length > 0 && (
                <ul>
                  {returns.map((r) => (
                    <li key={r.id}>{new Date(r.returnedAt).toLocaleDateString('de-CH')}: {r.quantity} Kapseln</li>
                  ))}
                </ul>
              )}
            </section>

            {sub.status !== 'CANCELLED' && (
              <form className="subscription-editor" onSubmit={save}>
                <h2>Abo ändern</h2>
                <label>Abo-Modell
                  <select value={form.planId} onChange={change('planId')}>
                    {plans.map((p) => <option key={p.id} value={p.id}>{p.name} ({chf(p.monthlyPrice)})</option>)}
                  </select>
                </label>
                <label>Kaffee
                  <select value={form.coffeeId} onChange={change('coffeeId')}>
                    {coffees.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                </label>
                <label>Lieferadresse <input value={form.address} required maxLength={200} onChange={change('address')} /></label>
                <label>Status
                  <select value={form.status} onChange={change('status')}>
                    {Object.entries(STATUS).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                  </select>
                </label>
                <button>Änderungen speichern</button>
              </form>
            )}
          </div>

          <p className="actions">
            <button type="button" className="secondary" onClick={() => { saveCode(''); setSub(null); setCode('') }}>Abmelden</button>
            <button type="button" className="danger" onClick={remove}>Abo und Daten löschen</button>
          </p>
        </>
      )}
    </>
  )
}
