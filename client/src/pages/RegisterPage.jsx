import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register, errorMessage } from '../api/api.js'

export default function RegisterPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ fullName: '', email: '', password: '', role: 'STUDENT' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  async function handleSubmit(e) {
    e.preventDefault()
    if (!form.fullName || !form.email) return setError('יש למלא שם ואימייל')
    if (form.password.length < 6) return setError('סיסמה של 6 תווים לפחות')
    setLoading(true)
    setError('')
    try {
      await register(form)
      navigate('/login')
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <h1>הרשמה</h1>
      <label>שם מלא<input value={form.fullName} onChange={set('fullName')} /></label>
      <label>אימייל<input type="email" value={form.email} onChange={set('email')} /></label>
      <label>סיסמה<input type="password" value={form.password} onChange={set('password')} /></label>
      <label>
        סוג משתמש
        <select value={form.role} onChange={set('role')}>
          <option value="STUDENT">סטודנט</option>
          <option value="TEACHER">מורה</option>
        </select>
      </label>
      {error && <p className="error">{error}</p>}
      <button disabled={loading}>{loading ? 'נרשם...' : 'הרשמה'}</button>
      <p>כבר רשומים? <Link to="/login">להתחברות</Link></p>
    </form>
  )
}
