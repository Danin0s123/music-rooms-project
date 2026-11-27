import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

// חוסם מסכים למי שלא מחובר או בלי הרשאה (ההרשאות האמיתיות נבדקות בשרת)
export default function ProtectedRoute({ roles, children }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (roles && !roles.includes(user.role)) return <Navigate to="/rooms" replace />
  return children
}
