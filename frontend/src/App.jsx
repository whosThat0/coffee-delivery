import { NavLink, Route, Routes } from 'react-router-dom'
import Home from './pages/Home.jsx'
import Order from './pages/Order.jsx'
import MySubscription from './pages/MySubscription.jsx'
import Admin from './pages/Admin.jsx'

export default function App() {
  return (
    <>
      <header>
        <NavLink to="/" className="logo" aria-label="Coffee Delivery Startseite">
          <span className="logo-mark" aria-hidden="true">C</span>
          <span>Coffee Delivery</span>
        </NavLink>
        <nav>
          <NavLink to="/bestellen">Abo bestellen</NavLink>
          <NavLink to="/abo">Mein Abo</NavLink>
          <NavLink to="/admin">Admin</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/bestellen" element={<Order />} />
          <Route path="/abo" element={<MySubscription />} />
          <Route path="/admin" element={<Admin />} />
        </Routes>
      </main>
      <footer>Schulprojekt M245 · Prototyp, keine echten Bestellungen oder Zahlungen</footer>
    </>
  )
}
