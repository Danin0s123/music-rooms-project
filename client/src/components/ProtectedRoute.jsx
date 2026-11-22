import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

// חוסם מסכים למשתמש לא מחובר או ללא הרשאה.
// זו נוחות למשתמש בלבד: ההרשאות האמיתיות נאכפות בצד השרת.
export default function ProtectedRoute({ roles, children }) {
  const { user } = useAuth()
  const location = useLocation()

  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  if (roles && !roles.includes(user.role)) return <Navigate to="/forbidden" replace />
  return children
}
