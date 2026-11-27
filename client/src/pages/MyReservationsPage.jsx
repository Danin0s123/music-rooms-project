import { useEffect, useState } from 'react'
import * as api from '../api/api.js'

// דרישות 3, 4: ההזמנות שלי וביטול
export default function MyReservationsPage() {
  const [reservations, setReservations] = useState(null)
  const [error, setError] = useState('')

  function load() {
    api.getMyReservations().then(setReservations).catch((err) => setError(api.errorMessage(err)))
  }

  useEffect(load, [])

  async function cancel(id) {
    setError('')
    try {
      await api.cancelReservation(id)
      load()
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  const show = (t) => t.replace('T', ' ').slice(0, 16)

  return (
    <div>
      <h1>ההזמנות שלי</h1>
      {error && <p className="error">{error}</p>}
      {!reservations && !error && <p>טוען...</p>}
      {reservations?.length === 0 && <p>אין הזמנות</p>}
      {reservations?.length > 0 && (
        <table>
          <thead>
            <tr><th>חדר</th><th>התחלה</th><th>סיום</th><th>סטטוס</th><th></th></tr>
          </thead>
          <tbody>
            {reservations.map((r) => (
              <tr key={r.id}>
                <td>{r.roomName}</td>
                <td>{show(r.startTime)}</td>
                <td>{show(r.endTime)}</td>
                <td>{r.status === 'ACTIVE' ? 'פעילה' : 'בוטלה'}</td>
                <td>{r.status === 'ACTIVE' && <button onClick={() => cancel(r.id)}>ביטול</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
