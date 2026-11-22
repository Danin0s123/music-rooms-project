import { useEffect, useState } from 'react'
import * as api from '../api/api.js'
import { ErrorMessage, Loading, SuccessMessage } from '../components/Message.jsx'
import { STATUS_LABELS, formatDateTime } from '../labels.js'

export default function AdminReservationsPage() {
  const [reservations, setReservations] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function load() {
    try {
      setReservations(await api.getAllReservations())
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  useEffect(() => { load() }, [])

  async function cancel(r) {
    if (!window.confirm(`לבטל את ההזמנה של ${r.userFullName} ב${r.roomName}?`)) return
    try {
      await api.cancelReservation(r.id)
      setError('')
      setSuccess('ההזמנה בוטלה')
      load()
    } catch (err) {
      setSuccess('')
      setError(api.errorMessage(err))
    }
  }

  return (
    <div>
      <h1>כל ההזמנות</h1>
      <ErrorMessage text={error} />
      <SuccessMessage text={success} />
      {reservations === null && !error && <Loading />}
      {reservations?.length === 0 && <p>אין הזמנות במערכת.</p>}
      {reservations?.length > 0 && (
        <table>
          <thead>
            <tr><th>#</th><th>משתמש</th><th>חדר</th><th>התחלה</th><th>סיום</th><th>סטטוס</th><th></th></tr>
          </thead>
          <tbody>
            {reservations.map((r) => (
              <tr key={r.id} className={r.status === 'CANCELLED' ? 'muted' : ''}>
                <td>{r.id}</td>
                <td>{r.userFullName}</td>
                <td>{r.roomName}</td>
                <td>{formatDateTime(r.startTime)}</td>
                <td>{formatDateTime(r.endTime)}</td>
                <td>{STATUS_LABELS[r.status]}</td>
                <td>{r.status === 'ACTIVE' && <button className="danger" onClick={() => cancel(r)}>ביטול</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
