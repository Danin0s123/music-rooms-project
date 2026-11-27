import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function NavBar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  return (
    <nav className="navbar">
      <NavLink to="/rooms">חדרים פנויים</NavLink>
      {user && <NavLink to="/my-reservations">ההזמנות שלי</NavLink>}
      {user?.role === 'ADMIN' && <NavLink to="/admin">ניהול חדרים</NavLink>}
      <span className="spacer" />
      {user ? (
        <>
          <span>{user.fullName}</span>
          <button onClick={() => { logout(); navigate('/login') }}>התנתקות</button>
        </>
      ) : (
        <>
          <NavLink to="/login">התחברות</NavLink>
          <NavLink to="/register">הרשמה</NavLink>
        </>
      )}
    </nav>
  )
}
