import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { api, chf } from '../api.js'
import { saveCode } from '../storage.js'

export default function Order() {
  const [params] = useSearchParams()
  const [plans, setPlans] = useState([])
  const [coffees, setCoffees] = useState([])
  const [form, setForm] = useState({ planId: params.get('plan') || '', coffeeId: '', customerName: '', email: '', address: '' })
  const [order, setOrder] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    Promise.all([api('/plans'), api('/coffees')])
      .then(([p, c]) => { setPlans(p); setCoffees(c) })
      .catch((e) => setError(e.message))
  }, [])

  const field = (name) => ({
    name,
    value: form[name],
    required: true,
    onChange: (e) => setForm({ ...form, [name]: e.target.value }),
  })

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      const created = await api('/subscriptions', {
        method: 'POST',
        body: { ...form, planId: Number(form.planId), coffeeId: Number(form.coffeeId) },
      })
      saveCode(created.accessCode)
      setOrder(created)
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  if (order) {
    return (
      <section>
        <h1>Bestellung bestätigt</h1>
        <p>Danke, {order.customerName}. Dein Abo «{order.plan.name}» mit {order.coffee.name} ist aktiv.</p>
        <p>Dein Abo-Code (bitte notieren, er ist dein Zugang):</p>
        <p><code>{order.accessCode}</code></p>
        <Link to="/abo" className="button">Zu meinem Abo</Link>
      </section>
    )
  }

  const plan = plans.find((p) => String(p.id) === String(form.planId))

  return (
    <form onSubmit={submit}>
      <h1>Abo bestellen</h1>
      <label>Abo-Modell
        <select {...field('planId')}>
          <option value="">Bitte wählen</option>
          {plans.map((p) => <option key={p.id} value={p.id}>{p.name} ({chf(p.monthlyPrice)})</option>)}
        </select>
      </label>
      <label>Kaffee
        <select {...field('coffeeId')}>
          <option value="">Bitte wählen</option>
          {coffees.map((c) => <option key={c.id} value={c.id}>{c.name} (Stärke {c.intensity})</option>)}
        </select>
      </label>
      <label>Name <input {...field('customerName')} maxLength={80} /></label>
      <label>E-Mail <input type="email" {...field('email')} maxLength={120} /></label>
      <label>Lieferadresse <input {...field('address')} maxLength={200} /></label>
      <p className="note">Prototyp: Bitte nur erfundene Angaben verwenden. Es wird nichts bezahlt oder verschickt.</p>
      {plan && <p className="price">Total: {chf(plan.monthlyPrice)} / Monat</p>}
      {error && <p className="error" role="alert">{error}</p>}
      <button disabled={busy}>Kostenpflichtig bestellen (simuliert)</button>
    </form>
  )
}
