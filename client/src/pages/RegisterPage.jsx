import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register, errorMessage } from '../api/api.js'
import { useAuth } from '../context/AuthContext.jsx'
import { ErrorMessage } from '../components/Message.jsx'

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function validate(form) {
  if (!form.fullName.trim()) return 'יש למלא שם מלא'
  if (form.fullName.length > 100) return 'שם מלא עד 100 תווים'
  if (!EMAIL_RE.test(form.email.trim())) return 'כתובת אימייל לא תקינה'
  if (form.password.length < 6) return 'סיסמה באורך 6 תווים לפחות'
  if (form.password !== form.confirm) return 'הסיסמאות לא זהות'
  return ''
}

export default function RegisterPage() {
  const navigate = useNavigate()
  const { login } = useAuth()
  const [form, setForm] = useState({ fullName: '', email: '', password: '', confirm: '', role: 'STUDENT' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  async function handleSubmit(e) {
    e.preventDefault()
    const problem = validate(form)
    if (problem) {
      setError(problem)
      return
    }
    setLoading(true)
    setError('')
    try {
      const email = form.email.trim()
      await register({ fullName: form.fullName.trim(), email, password: form.password, role: form.role })
      await login(email, form.password)
      navigate('/rooms', { replace: true })
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="narrow">
      <h1>הרשמה</h1>
      <form onSubmit={handleSubmit} className="form" noValidate>
        <label>שם מלא<input value={form.fullName} onChange={set('fullName')} /></label>
        <label>אימייל<input type="email" dir="ltr" value={form.email} onChange={set('email')} /></label>
        <label>סיסמה<input type="password" dir="ltr" value={form.password} onChange={set('password')} /></label>
        <label>אימות סיסמה<input type="password" dir="ltr" value={form.confirm} onChange={set('confirm')} /></label>
        <label>
          סוג משתמש
          <select value={form.role} onChange={set('role')}>
            <option value="STUDENT">סטודנט</option>
            <option value="TEACHER">מורה</option>
          </select>
        </label>
        <ErrorMessage text={error} />
        <button type="submit" disabled={loading}>{loading ? 'נרשם...' : 'הרשמה'}</button>
      </form>
      <p>כבר רשומים? <Link to="/login">להתחברות</Link></p>
    </div>
  )
}
