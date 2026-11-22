import { Link } from 'react-router-dom'

export default function ForbiddenPage() {
  return (
    <div className="narrow">
      <h1>אין הרשאה</h1>
      <p>לסוג המשתמש שלך אין גישה למסך הזה.</p>
      <Link to="/rooms">חזרה לחדרים הפנויים</Link>
    </div>
  )
}
