// כל הפניות לשרת מרוכזות בקובץ הזה
import axios from 'axios'

const http = axios.create({ baseURL: (import.meta.env.VITE_API_URL || '') + '/api' })

// מוסיף את פרטי ההתחברות (HTTP Basic) לכל בקשה
http.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('token')
  if (token && !config.headers.Authorization) config.headers.Authorization = 'Basic ' + token
  return config
})

export function makeToken(email, password) {
  return btoa(String.fromCharCode(...new TextEncoder().encode(email + ':' + password)))
}

export function errorMessage(err) {
  if (!err.response) return 'אין חיבור לשרת'
  if (err.response.status === 401) return 'יש להתחבר'
  if (err.response.status === 403) return 'אין לך הרשאה לפעולה הזו'
  return err.response.data?.message || 'שגיאה ' + err.response.status
}

export const login = (email, password) =>
  http.post('/auth/login', null, { headers: { Authorization: 'Basic ' + makeToken(email, password) } })
    .then((r) => r.data)
export const register = (data) => http.post('/auth/register', data).then((r) => r.data)

export const getRooms = () => http.get('/rooms').then((r) => r.data)
export const getAvailableRooms = (params) => http.get('/rooms/available', { params }).then((r) => r.data)
export const createRoom = (data) => http.post('/rooms', data).then((r) => r.data)
export const setRoomEquipment = (roomId, equipmentId, data) =>
  http.put(`/rooms/${roomId}/equipment/${equipmentId}`, data).then((r) => r.data)

export const getEquipment = () => http.get('/equipment').then((r) => r.data)

export const createReservation = (data) => http.post('/reservations', data).then((r) => r.data)
export const getMyReservations = () => http.get('/reservations/me').then((r) => r.data)
export const cancelReservation = (id) => http.patch(`/reservations/${id}/cancel`).then((r) => r.data)
