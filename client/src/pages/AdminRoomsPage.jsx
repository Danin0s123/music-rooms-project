import { useEffect, useState } from 'react'
import * as api from '../api/api.js'
import RoomCard from '../components/RoomCard.jsx'
import { ErrorMessage, Loading, SuccessMessage } from '../components/Message.jsx'
import { CONDITION_LABELS } from '../labels.js'

const EMPTY_ROOM = { roomName: '', capacity: '', acoustics: '' }

function validateRoom(f) {
  if (!f.roomName.trim()) return 'יש למלא שם חדר'
  const cap = Number(f.capacity)
  if (!Number.isInteger(cap) || cap < 1 || cap > 200) return 'קיבולת חייבת להיות מספר שלם בין 1 ל-200'
  return ''
}

// טופס קטן לשיוך ציוד לחדר או לעדכון מצב הציוד (דרישת מערכת 5.2)
function RoomEquipmentForm({ room, equipment, onSaved, onError }) {
  const [f, setF] = useState({ equipmentId: '', quantity: 1, conditionStatus: 'WORKING' })

  async function save(e) {
    e.preventDefault()
    if (!f.equipmentId) return onError('יש לבחור ציוד')
    if (!(Number(f.quantity) >= 1)) return onError('כמות חייבת להיות 1 לפחות')
    try {
      await api.setRoomEquipment(room.id, f.equipmentId, {
        quantity: Number(f.quantity), conditionStatus: f.conditionStatus,
      })
      onSaved(`הציוד ב${room.roomName} עודכן`)
    } catch (err) {
      onError(api.errorMessage(err))
    }
  }

  return (
    <form className="mini-form" onSubmit={save}>
      <select value={f.equipmentId} onChange={(e) => setF({ ...f, equipmentId: e.target.value })}>
        <option value="">בחירת ציוד</option>
        {equipment.map((e) => <option key={e.id} value={e.id}>{e.equipmentName}</option>)}
      </select>
      <input type="number" min="1" value={f.quantity} onChange={(e) => setF({ ...f, quantity: e.target.value })} />
      <select value={f.conditionStatus} onChange={(e) => setF({ ...f, conditionStatus: e.target.value })}>
        {Object.entries(CONDITION_LABELS).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
      </select>
      <button type="submit">שמירה</button>
    </form>
  )
}

export default function AdminRoomsPage() {
  const [rooms, setRooms] = useState(null)
  const [equipment, setEquipment] = useState([])
  const [form, setForm] = useState(EMPTY_ROOM)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function load() {
    try {
      const [r, e] = await Promise.all([api.getRooms(true), api.getEquipment()])
      setRooms(r)
      setEquipment(e)
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  useEffect(() => { load() }, [])

  function done(msg) {
    setError('')
    setSuccess(msg)
    load()
  }

  function fail(msg) {
    setSuccess('')
    setError(msg)
  }

  async function createRoom(e) {
    e.preventDefault()
    const problem = validateRoom(form)
    if (problem) return fail(problem)
    try {
      await api.createRoom({ roomName: form.roomName.trim(), capacity: Number(form.capacity),
        acoustics: form.acoustics.trim(), active: true })
      setForm(EMPTY_ROOM)
      done('החדר נוסף')
    } catch (err) {
      fail(api.errorMessage(err))
    }
  }

  async function toggleActive(room) {
    try {
      await api.updateRoom(room.id, { roomName: room.roomName, capacity: room.capacity,
        acoustics: room.acoustics, active: !room.active })
      done(room.active ? 'החדר הושבת' : 'החדר הופעל')
    } catch (err) {
      fail(api.errorMessage(err))
    }
  }

  async function removeRoom(room) {
    if (!window.confirm(`למחוק את ${room.roomName}?`)) return
    try {
      await api.deleteRoom(room.id)
      done('החדר נמחק')
    } catch (err) {
      fail(api.errorMessage(err))
    }
  }

  async function removeEquipment(room, equipmentId) {
    try {
      await api.removeRoomEquipment(room.id, equipmentId)
      done('הציוד הוסר מהחדר')
    } catch (err) {
      fail(api.errorMessage(err))
    }
  }

  return (
    <div>
      <h1>ניהול חדרים</h1>
      <form className="form inline-form" onSubmit={createRoom} noValidate>
        <label>שם חדר<input value={form.roomName} onChange={(e) => setForm({ ...form, roomName: e.target.value })} /></label>
        <label>קיבולת<input type="number" min="1" value={form.capacity}
                            onChange={(e) => setForm({ ...form, capacity: e.target.value })} /></label>
        <label>אקוסטיקה<input value={form.acoustics} onChange={(e) => setForm({ ...form, acoustics: e.target.value })} /></label>
        <button type="submit">הוספת חדר</button>
      </form>

      <ErrorMessage text={error} />
      <SuccessMessage text={success} />
      {rooms === null && !error && <Loading />}

      <div className="grid">
        {rooms?.map((room) => (
          <RoomCard key={room.id} room={room}>
            <p>{room.active ? 'פעיל' : 'מושבת'}</p>
            {room.equipment.map((e) => (
              <button key={e.equipmentId} className="link-button" onClick={() => removeEquipment(room, e.equipmentId)}>
                הסרת {e.equipmentName}
              </button>
            ))}
            <RoomEquipmentForm room={room} equipment={equipment} onSaved={done} onError={fail} />
            <div className="actions">
              <button onClick={() => toggleActive(room)}>{room.active ? 'השבתה' : 'הפעלה'}</button>
              <button className="danger" onClick={() => removeRoom(room)}>מחיקה</button>
            </div>
          </RoomCard>
        ))}
      </div>
    </div>
  )
}
