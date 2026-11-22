import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import * as api from '../api/api.js'
import { useAuth } from '../context/AuthContext.jsx'
import RoomCard from '../components/RoomCard.jsx'
import { ErrorMessage, Loading, SuccessMessage } from '../components/Message.jsx'
import { MAX_HOURS, toIso } from '../labels.js'

const REFRESH_MS = 5000 // דרישת מערכת 1.3: עדכון זמינות תוך 5 שניות בלי רענון ידני

const pad = (n) => String(n).padStart(2, '0')
const dateStr = (d) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`

function today() {
  return dateStr(new Date())
}

// ברירת מחדל לטופס: השעה העגולה הבאה, למשך שעה
function defaultSlot() {
  const d = new Date()
  d.setMinutes(0, 0, 0)
  d.setHours(d.getHours() + 1)
  if (d.getHours() === 23 || d.getHours() < 8) {
    if (d.getHours() === 23) d.setDate(d.getDate() + 1)
    d.setHours(10)
  }
  return { date: dateStr(d), start: `${pad(d.getHours())}:00`, end: `${pad(d.getHours() + 1)}:00` }
}

function validate(f) {
  if (!f.date || !f.start || !f.end) return 'יש לבחור תאריך, שעת התחלה ושעת סיום'
  const start = new Date(toIso(f.date, f.start))
  const end = new Date(toIso(f.date, f.end))
  if (end <= start) return 'שעת הסיום חייבת להיות אחרי שעת ההתחלה'
  if (start <= new Date()) return 'אפשר לחפש ולהזמין רק לזמן עתידי'
  if ((end - start) / 3600000 > MAX_HOURS) return `משך הזמנה מקסימלי הוא ${MAX_HOURS} שעות`
  return ''
}

export default function AvailableRoomsPage() {
  const { hasRole, isLoggedIn } = useAuth()
  const canBook = hasRole('STUDENT', 'TEACHER')

  const [form, setForm] = useState(() => ({ ...defaultSlot(), equipmentId: '', acoustics: '' }))
  const [query, setQuery] = useState(null) // החיפוש האחרון שבוצע
  const [equipment, setEquipment] = useState([])
  const [rooms, setRooms] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [bookingId, setBookingId] = useState(null)

  useEffect(() => {
    api.getEquipment().then(setEquipment).catch(() => setEquipment([]))
  }, [])

  const search = useCallback(async (q, silent = false) => {
    if (!silent) setLoading(true)
    try {
      const params = { start: toIso(q.date, q.start), end: toIso(q.date, q.end) }
      if (q.equipmentId) params.equipmentId = q.equipmentId
      if (q.acoustics.trim()) params.acoustics = q.acoustics.trim()
      setRooms(await api.getAvailableRooms(params))
      if (!silent) setError('')
    } catch (err) {
      setError(api.errorMessage(err))
    } finally {
      if (!silent) setLoading(false)
    }
  }, [])

  // רענון אוטומטי כל 5 שניות לחיפוש האחרון
  useEffect(() => {
    if (!query) return undefined
    const id = setInterval(() => search(query, true), REFRESH_MS)
    return () => clearInterval(id)
  }, [query, search])

  function handleSubmit(e) {
    e.preventDefault()
    setSuccess('')
    const problem = validate(form)
    if (problem) {
      setError(problem)
      return
    }
    setQuery({ ...form })
    search(form)
  }

  async function book(room) {
    setBookingId(room.id)
    setError('')
    setSuccess('')
    try {
      await api.createReservation({
        roomId: room.id,
        startTime: toIso(query.date, query.start),
        endTime: toIso(query.date, query.end),
      })
      setSuccess(`${room.roomName} הוזמן בהצלחה. אפשר לראות אותו ב"ההזמנות שלי".`)
      search(query, true)
    } catch (err) {
      setError(api.errorMessage(err))
      search(query, true)
    } finally {
      setBookingId(null)
    }
  }

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  return (
    <div>
      <h1>חדרים פנויים</h1>
      <form className="form inline-form" onSubmit={handleSubmit} noValidate>
        <label>תאריך<input type="date" value={form.date} min={today()} onChange={set('date')} /></label>
        <label>משעה<input type="time" step="900" value={form.start} onChange={set('start')} /></label>
        <label>עד שעה<input type="time" step="900" value={form.end} onChange={set('end')} /></label>
        <label>
          ציוד
          <select value={form.equipmentId} onChange={set('equipmentId')}>
            <option value="">כל החדרים</option>
            {equipment.map((e) => <option key={e.id} value={e.id}>{e.equipmentName}</option>)}
          </select>
        </label>
        <label>אקוסטיקה<input value={form.acoustics} placeholder="למשל: אולפן" onChange={set('acoustics')} /></label>
        <button type="submit" disabled={loading}>חיפוש</button>
      </form>

      <ErrorMessage text={error} />
      <SuccessMessage text={success} />
      {loading && <Loading text="מחפש חדרים פנויים..." />}

      {!loading && rooms && rooms.length === 0 && (
        <div className="alert alert-info">
          {query?.equipmentId
            ? 'אין חדר פנוי עם הציוד המבוקש בזמן הזה. נסו שעה אחרת, או חפשו בלי סינון ציוד.'
            : 'אין חדרים פנויים בזמן הזה. נסו שעה אחרת.'}
        </div>
      )}

      {rooms && rooms.length > 0 && (
        <>
          <p className="muted">הרשימה מתעדכנת אוטומטית כל 5 שניות.</p>
          <div className="grid">
            {rooms.map((room) => (
              <RoomCard key={room.id} room={room}>
                {canBook && (
                  <button onClick={() => book(room)} disabled={bookingId !== null}>
                    {bookingId === room.id ? 'מזמין...' : 'הזמנת החדר'}
                  </button>
                )}
                {!isLoggedIn && <p className="muted"><Link to="/login">התחברו</Link> כדי להזמין</p>}
              </RoomCard>
            ))}
          </div>
        </>
      )}
    </div>
  )
}
