import { CONDITION_LABELS } from '../labels.js'

export default function RoomCard({ room, children }) {
  return (
    <div className="card">
      <h3>{room.roomName}</h3>
      <p>קיבולת: {room.capacity} · אקוסטיקה: {room.acoustics || 'לא צוין'}</p>
      {room.equipment.length > 0 ? (
        <ul className="equipment-list">
          {room.equipment.map((e) => (
            <li key={e.equipmentId} className={e.conditionStatus !== 'WORKING' ? 'muted' : ''}>
              {e.equipmentName} × {e.quantity} ({CONDITION_LABELS[e.conditionStatus]})
            </li>
          ))}
        </ul>
      ) : (
        <p className="muted">אין ציוד רשום</p>
      )}
      {children}
    </div>
  )
}
