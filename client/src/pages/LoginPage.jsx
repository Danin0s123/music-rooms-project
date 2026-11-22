import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { errorMessage } from '../api/api.js'
import { ErrorMessage } from '../components/Message.jsx'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    if (!form.email.trim() || !form.password) {
      setError('יש למלא אימייל וסיסמה')
      return
    }
    setLoading(true)
    setError('')
    try {
      const user = await login(form.email.trim(), form.password)
      const fallback = user.role === 'ADMIN' ? '/admin/rooms' : '/rooms'
      navigate(location.state?.from || fallback, { replace: true })
    } catch (err) {
      setError(err.response?.status === 401 ? 'אימייל או סיסמה שגויים' : errorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="narrow">
      <h1>התחברות</h1>
      <form onSubmit={handleSubmit} className="form" noValidate>
        <label>
          אימייל
          <input type="email" value={form.email} dir="ltr"
                 onChange={(e) => setForm({ ...form, email: e.target.value })} />
        </label>
        <label>
          סיסמה
          <input type="password" value={form.password} dir="ltr"
                 onChange={(e) => setForm({ ...form, password: e.target.value })} />
        </label>
        <ErrorMessage text={error} />
        <button type="submit" disabled={loading}>{loading ? 'מתחבר...' : 'התחברות'}</button>
      </form>
      <p>אין לך משתמש? <Link to="/register">להרשמה</Link></p>
    </div>
  )
}
