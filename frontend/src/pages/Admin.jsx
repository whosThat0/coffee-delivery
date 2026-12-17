import { useState } from 'react'
import { api, chf } from '../api.js'

const RESOURCES = {
  coffees: {
    title: 'Kaffees',
    fields: [
      ['name', 'Name', 'text'], ['origin', 'Herkunft', 'text'], ['intensity', 'Stärke (1–10)', 'number'],
      ['flavorNotes', 'Aromen', 'text'], ['brewTip', 'Barista-Tipp', 'text'],
    ],
  },
  plans: {
    title: 'Abo-Modelle',
    fields: [
      ['name', 'Name', 'text'], ['description', 'Beschreibung', 'text'],
      ['capsulesPerMonth', 'Kapseln pro Monat', 'number'], ['monthlyPrice', 'Preis CHF', 'number'],
      ['machineIncluded', 'Maschine inklusive', 'checkbox'],
    ],
  },
}

const emptyItem = (type) =>
  Object.fromEntries(RESOURCES[type].fields.map(([key, , kind]) => [key, kind === 'checkbox' ? false : '']))

export default function Admin() {
  const [adminKey, setAdminKey] = useState('')
  const [data, setData] = useState(null)
  const [editing, setEditing] = useState(null) // { type, item }
  const [error, setError] = useState('')

  async function reload() {
    const [subscriptions, coffees, plans] = await Promise.all([
      api('/admin/subscriptions', { adminKey }), api('/coffees'), api('/plans'),
    ])
    setData({ subscriptions, coffees, plans })
  }

  async function run(action) {
    setError('')
    try {
      await action()
      await reload()
    } catch (e) {
      setError(e.message)
    }
  }

  if (!data) {
    return (
      <form onSubmit={(e) => { e.preventDefault(); run(async () => {}) }}>
        <h1>Admin</h1>
        <label>Admin-Schlüssel
          <input type="password" required value={adminKey} onChange={(e) => setAdminKey(e.target.value)} />
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <button>Anmelden</button>
      </form>
    )
  }

  const save = (event) => {
    event.preventDefault()
    const { type, item } = editing
    run(async () => {
      await api(item.id ? `/${type}/${item.id}` : `/${type}`, { method: item.id ? 'PUT' : 'POST', body: item, adminKey })
      setEditing(null)
    })
  }

  return (
    <>
      <h1>Admin</h1>
      {error && <p className="error" role="alert">{error}</p>}

      <h2>Abos ({data.subscriptions.length})</h2>
      <div className="scroll">
        <table>
          <thead><tr><th>Name</th><th>Modell</th><th>Status</th><th>Zurück / geliefert</th><th></th></tr></thead>
          <tbody>
            {data.subscriptions.map((s) => (
              <tr key={s.accessCode}>
                <td>{s.customerName}</td><td>{s.plan.name}</td><td>{s.status}</td>
                <td>{s.returnedCapsules} / {s.deliveredCapsules}</td>
                <td>
                  {s.status === 'ACTIVE' && (
                    <button onClick={() => run(() => api(`/admin/subscriptions/${s.accessCode}/deliveries`, { method: 'POST', adminKey }))}>
                      Lieferung erfassen
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {Object.entries(RESOURCES).map(([type, config]) => (
        <section key={type}>
          <h2>{config.title}</h2>
          <div className="resource-layout">
            <div className="resource-list">
              <ul>
                {data[type].map((item) => (
                  <li key={item.id} className={editing?.type === type && editing.item.id === item.id ? 'resource-item active' : 'resource-item'}>
                    <span>{item.name}{type === 'plans' && ` (${chf(item.monthlyPrice)})`}</span>
                    <span className="resource-actions">
                      <button className="secondary" onClick={() => setEditing({ type, item })}>Bearbeiten</button>
                      <button className="danger" onClick={() => window.confirm(`${item.name} löschen?`) && run(() => api(`/${type}/${item.id}`, { method: 'DELETE', adminKey }))}>
                        Löschen
                      </button>
                    </span>
                  </li>
                ))}
              </ul>
              <button onClick={() => setEditing({ type, item: emptyItem(type) })}>Neu: {config.title}</button>
            </div>
            {editing?.type === type && (
              <form className="resource-editor" onSubmit={save}>
                {config.fields.map(([key, label, kind]) => (
                  <label key={key}>{label}
                    <input
                      type={kind}
                      step={key === 'monthlyPrice' ? '0.05' : undefined}
                      required={kind !== 'checkbox'}
                      {...(kind === 'checkbox' ? { checked: editing.item[key] } : { value: editing.item[key] })}
                      onChange={(e) => setEditing({
                        type,
                        item: { ...editing.item, [key]: kind === 'checkbox' ? e.target.checked : e.target.value },
                      })}
                    />
                  </label>
                ))}
                <div className="actions">
                  <button>Speichern</button>
                  <button type="button" className="secondary" onClick={() => setEditing(null)}>Abbrechen</button>
                </div>
              </form>
            )}
          </div>
        </section>
      ))}
    </>
  )
}
