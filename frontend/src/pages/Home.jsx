import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, chf } from '../api.js'

export default function Home() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [maxIntensity, setMaxIntensity] = useState(10)

  useEffect(() => {
    Promise.all([api('/plans'), api('/coffees'), api('/stats')])
      .then(([plans, coffees, stats]) => setData({ plans, coffees, stats }))
      .catch((e) => setError(e.message))
  }, [])

  if (error) return <p className="error" role="alert">{error}</p>
  if (!data) return <p>Lädt … (auf Gratis-Hosting kann der erste Aufruf etwa eine Minute dauern)</p>

  const coffees = data.coffees.filter((c) => c.intensity <= maxIntensity)

  return (
    <>
      <section className="hero">
        <h1>Guter Kaffee zuhause, Kapseln im Kreislauf</h1>
        <p>Maschine und Kapseln im Abo. Leere Kapseln gibst du zurück und erhältst 5 Rappen pro Stück gutgeschrieben.</p>
        <div className="hero-actions">
          <Link to="/bestellen" className="button">Abo bestellen</Link>
          <p className="stat">
            Rückgabequote: <strong>{data.stats.returnRatePercent} %</strong> (Ziel: {data.stats.targetPercent} %)
          </p>
        </div>
      </section>

      <h2>Abo-Modelle</h2>
      <div className="grid">
        {data.plans.map((p) => (
          <article key={p.id}>
            <h3>{p.name}</h3>
            <p>{p.description}</p>
            <p className="price">{chf(p.monthlyPrice)} / Monat</p>
            <Link to={`/bestellen?plan=${p.id}`}>{p.name} wählen</Link>
          </article>
        ))}
      </div>

      <h2>Unsere Kaffees</h2>
      <label className="inline">
        Maximale Stärke: {maxIntensity}
        <input type="range" min="1" max="10" value={maxIntensity}
          onChange={(e) => setMaxIntensity(Number(e.target.value))} />
      </label>
      {coffees.length === 0 && <p>Kein Kaffee in dieser Stärke.</p>}
      <div className="grid">
        {coffees.map((c) => (
          <article key={c.id}>
            <h3>{c.name}</h3>
            <p>{c.origin} · Stärke {c.intensity}/10</p>
            <p>{c.flavorNotes}</p>
            <details>
              <summary>Barista-Tipp</summary>
              <p>{c.brewTip}</p>
            </details>
          </article>
        ))}
      </div>
    </>
  )
}
