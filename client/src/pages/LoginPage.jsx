import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    if (!email || !password) return setError('יש למלא אימייל וסיסמה')
    setLoading(true)
    setError('')
    try {
      await login(email, password)
      navigate('/rooms')
    } catch {
      setError('אימייל או סיסמה שגויים')
    } finally {
      setLoading(false)
    }
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <h1>התחברות</h1>
      <label>אימייל<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} /></label>
      <label>סיסמה<input type="password" value={password} onChange={(e) => setPassword(e.target.value)} /></label>
      {error && <p className="error">{error}</p>}
      <button disabled={loading}>{loading ? 'מתחבר...' : 'התחברות'}</button>
      <p>אין לך משתמש? <Link to="/register">להרשמה</Link></p>
    </form>
  )
}
