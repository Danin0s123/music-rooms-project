import { useEffect, useState } from 'react'
import * as api from '../api/api.js'
import { useAuth } from '../context/AuthContext.jsx'

// דרישות 1, 2, 5: חיפוש חדרים פנויים לפי תאריך, שעה וציוד, והזמנה
export default function RoomsPage() {
  const { user } = useAuth()
  const canBook = user?.role === 'STUDENT' || user?.role === 'TEACHER'
  const [form, setForm] = useState({ date: new Date().toISOString().slice(0, 10), start: '', end: '', equipmentId: '' })
  const [search, setSearch] = useState(null)
  const [equipment, setEquipment] = useState([])
  const [rooms, setRooms] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    api.getEquipment().then(setEquipment)
  }, [])

  // דרישת מערכת 1.3: הרשימה מתעדכנת כל 5 שניות
  useEffect(() => {
    if (!search) return
    load(search)
    const timer = setInterval(() => load(search), 5000)
    return () => clearInterval(timer)
  }, [search])

  async function load(s) {
    try {
      const params = { start: `${s.date}T${s.start}:00`, end: `${s.date}T${s.end}:00` }
      if (s.equipmentId) params.equipmentId = s.equipmentId
      setRooms(await api.getAvailableRooms(params))
    } catch (err) {
      setError(api.errorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  function handleSearch(e) {
    e.preventDefault()
    setError('')
    setMessage('')
    if (!form.start || !form.end) return setError('יש לבחור שעת התחלה ושעת סיום')
    if (form.end <= form.start) return setError('שעת הסיום חייבת להיות אחרי שעת ההתחלה')
    setLoading(true)
    setSearch({ ...form })
  }

  async function book(room) {
    setError('')
    try {
      await api.createReservation({
        roomId: room.id,
        startTime: `${search.date}T${search.start}:00`,
        endTime: `${search.date}T${search.end}:00`,
      })
      setMessage(`${room.roomName} הוזמן בהצלחה`)
      load(search)
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  return (
    <div>
      <h1>חדרים פנויים</h1>
      <form className="search" onSubmit={handleSearch}>
        <label>תאריך<input type="date" value={form.date} onChange={set('date')} /></label>
        <label>משעה<input type="time" value={form.start} onChange={set('start')} /></label>
        <label>עד שעה<input type="time" value={form.end} onChange={set('end')} /></label>
        <label>
          ציוד
          <select value={form.equipmentId} onChange={set('equipmentId')}>
            <option value="">הכול</option>
            {equipment.map((e) => <option key={e.id} value={e.id}>{e.equipmentName}</option>)}
          </select>
        </label>
        <button>חיפוש</button>
      </form>

      {error && <p className="error">{error}</p>}
      {message && <p className="success">{message}</p>}
      {loading && <p>טוען...</p>}
      {rooms && rooms.length === 0 && <p>אין חדר פנוי בזמן הזה. נסו שעה אחרת או ציוד אחר.</p>}

      <div className="cards">
        {rooms?.map((room) => (
          <div className="card" key={room.id}>
            <h3>{room.roomName}</h3>
            <p>קיבולת: {room.capacity} | אקוסטיקה: {room.acoustics}</p>
            <p>ציוד: {room.equipment.map((e) => e.equipmentName).join(', ') || 'אין'}</p>
            {canBook && <button onClick={() => book(room)}>הזמנה</button>}
          </div>
        ))}
      </div>
    </div>
  )
}
