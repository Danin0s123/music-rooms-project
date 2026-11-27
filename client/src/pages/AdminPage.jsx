import { useEffect, useState } from 'react'
import * as api from '../api/api.js'

const STATUS = { WORKING: 'תקין', MISSING: 'חסר', IN_REPAIR: 'בתיקון' }

// מנהל מערכת: הוספת חדר ועדכון ציוד ומצבו בחדר (דרישת מערכת 5.2)
export default function AdminPage() {
  const [rooms, setRooms] = useState([])
  const [equipment, setEquipment] = useState([])
  const [newRoom, setNewRoom] = useState({ roomName: '', capacity: '', acoustics: '' })
  const [update, setUpdate] = useState({ roomId: '', equipmentId: '', conditionStatus: 'WORKING' })
  const [error, setError] = useState('')

  function load() {
    api.getRooms().then(setRooms)
    api.getEquipment().then(setEquipment)
  }

  useEffect(load, [])

  async function addRoom(e) {
    e.preventDefault()
    setError('')
    if (!newRoom.roomName || !(newRoom.capacity > 0)) return setError('יש למלא שם חדר וקיבולת')
    try {
      await api.createRoom({ ...newRoom, capacity: Number(newRoom.capacity) })
      setNewRoom({ roomName: '', capacity: '', acoustics: '' })
      load()
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  async function saveEquipment(e) {
    e.preventDefault()
    setError('')
    if (!update.roomId || !update.equipmentId) return setError('יש לבחור חדר וציוד')
    try {
      await api.setRoomEquipment(update.roomId, update.equipmentId,
        { quantity: 1, conditionStatus: update.conditionStatus })
      load()
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  return (
    <div>
      <h1>ניהול חדרים</h1>
      {error && <p className="error">{error}</p>}

      <h2>הוספת חדר</h2>
      <form className="search" onSubmit={addRoom}>
        <input placeholder="שם חדר" value={newRoom.roomName}
               onChange={(e) => setNewRoom({ ...newRoom, roomName: e.target.value })} />
        <input type="number" placeholder="קיבולת" value={newRoom.capacity}
               onChange={(e) => setNewRoom({ ...newRoom, capacity: e.target.value })} />
        <input placeholder="אקוסטיקה" value={newRoom.acoustics}
               onChange={(e) => setNewRoom({ ...newRoom, acoustics: e.target.value })} />
        <button>הוספה</button>
      </form>

      <h2>עדכון ציוד בחדר</h2>
      <form className="search" onSubmit={saveEquipment}>
        <select value={update.roomId} onChange={(e) => setUpdate({ ...update, roomId: e.target.value })}>
          <option value="">חדר</option>
          {rooms.map((r) => <option key={r.id} value={r.id}>{r.roomName}</option>)}
        </select>
        <select value={update.equipmentId} onChange={(e) => setUpdate({ ...update, equipmentId: e.target.value })}>
          <option value="">ציוד</option>
          {equipment.map((e) => <option key={e.id} value={e.id}>{e.equipmentName}</option>)}
        </select>
        <select value={update.conditionStatus}
                onChange={(e) => setUpdate({ ...update, conditionStatus: e.target.value })}>
          {Object.entries(STATUS).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
        </select>
        <button>שמירה</button>
      </form>

      <h2>כל החדרים</h2>
      <table>
        <thead><tr><th>חדר</th><th>קיבולת</th><th>ציוד</th></tr></thead>
        <tbody>
          {rooms.map((r) => (
            <tr key={r.id}>
              <td>{r.roomName}</td>
              <td>{r.capacity}</td>
              <td>{r.equipment.map((e) => `${e.equipmentName} (${STATUS[e.conditionStatus]})`).join(', ')}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
