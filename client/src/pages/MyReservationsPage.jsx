import { useEffect, useState } from 'react'
import * as api from '../api/api.js'
import { ErrorMessage, Loading, SuccessMessage } from '../components/Message.jsx'
import { STATUS_LABELS, formatDateTime } from '../labels.js'

export default function MyReservationsPage() {
  const [reservations, setReservations] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function load() {
    try {
      setReservations(await api.getMyReservations())
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  useEffect(() => { load() }, [])

  async function cancel(r) {
    if (!window.confirm(`לבטל את ההזמנה של ${r.roomName}?`)) return
    setError('')
    setSuccess('')
    try {
      await api.cancelReservation(r.id)
      setSuccess('ההזמנה בוטלה והחדר שוחרר לאחרים.')
      load()
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  return (
    <div>
      <h1>ההזמנות שלי</h1>
      <ErrorMessage text={error} />
      <SuccessMessage text={success} />
      {reservations === null && !error && <Loading />}
      {reservations?.length === 0 && <p>עדיין אין לך הזמנות.</p>}
      {reservations?.length > 0 && (
        <table>
          <thead>
            <tr><th>חדר</th><th>התחלה</th><th>סיום</th><th>סטטוס</th><th></th></tr>
          </thead>
          <tbody>
            {reservations.map((r) => (
              <tr key={r.id} className={r.status === 'CANCELLED' ? 'muted' : ''}>
                <td>{r.roomName}</td>
                <td>{formatDateTime(r.startTime)}</td>
                <td>{formatDateTime(r.endTime)}</td>
                <td>{STATUS_LABELS[r.status]}</td>
                <td>
                  {r.status === 'ACTIVE' && new Date(r.startTime) > new Date() && (
                    <button className="danger" onClick={() => cancel(r)}>ביטול</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
