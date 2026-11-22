import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { ROLE_LABELS } from '../labels.js'

export default function NavBar() {
  const { user, hasRole, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <nav className="navbar">
      <span className="brand">🎵 חדרי אימון</span>
      <NavLink to="/rooms">חדרים פנויים</NavLink>
      {hasRole('STUDENT', 'TEACHER', 'ADMIN') && <NavLink to="/my-reservations">ההזמנות שלי</NavLink>}
      {hasRole('ADMIN') && (
        <>
          <NavLink to="/admin/rooms">ניהול חדרים</NavLink>
          <NavLink to="/admin/equipment">ניהול ציוד</NavLink>
          <NavLink to="/admin/reservations">כל ההזמנות</NavLink>
        </>
      )}
      <span className="spacer" />
      {user ? (
        <>
          <span className="who">{user.fullName} ({ROLE_LABELS[user.role]})</span>
          <button className="link-button" onClick={handleLogout}>התנתקות</button>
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
