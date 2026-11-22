// כל הפניות לשרת מרוכזות בקובץ הזה
import axios from 'axios'

// ריק = אותה כתובת של צד הלקוח, ו-Vite מעביר את /api לשרת (vite.config.js).
// אפשר לפנות ישירות לשרת עם VITE_API_URL=http://localhost:8080 (השרת מאפשר CORS)
const API_URL = import.meta.env.VITE_API_URL || ''
const STORAGE_KEY = 'musicRoomsAuth'

const http = axios.create({ baseURL: `${API_URL}/api` })

// קידוד אימייל:סיסמה ל-HTTP Basic (תומך גם בתווים בעברית)
export function makeBasicToken(email, password) {
  const bytes = new TextEncoder().encode(`${email}:${password}`)
  let binary = ''
  bytes.forEach((b) => { binary += String.fromCharCode(b) })
  return btoa(binary)
}

export function loadStoredAuth() {
  try {
    return JSON.parse(sessionStorage.getItem(STORAGE_KEY))
  } catch {
    return null
  }
}

export function storeAuth(auth) {
  if (auth) sessionStorage.setItem(STORAGE_KEY, JSON.stringify(auth))
  else sessionStorage.removeItem(STORAGE_KEY)
}

// מוסיף את כותרת ההזדהות לכל בקשה, אם המשתמש מחובר
http.interceptors.request.use((config) => {
  const auth = loadStoredAuth()
  if (auth?.token && !config.headers.Authorization) {
    config.headers.Authorization = `Basic ${auth.token}`
  }
  return config
})

// הודעת שגיאה ברורה מתוך תשובת השרת
export function errorMessage(error) {
  if (!error.response) return 'אין חיבור לשרת. ודאו שצד השרת רץ על פורט 8080.'
  const data = error.response.data
  if (error.response.status >= 500 && !data?.message) return 'אין חיבור לשרת. ודאו שצד השרת רץ על פורט 8080.'
  if (data?.fieldErrors) return Object.values(data.fieldErrors).join(' · ')
  if (data?.message) return data.message
  return `שגיאה ${error.response.status}`
}

// ---- התחברות והרשמה ----
export const login = (email, password) =>
  http.post('/auth/login', null, {
    headers: { Authorization: `Basic ${makeBasicToken(email, password)}` },
  }).then((r) => r.data)

export const register = (data) => http.post('/auth/register', data).then((r) => r.data)

// ---- חדרים ----
export const getRooms = (all = false) => http.get('/rooms', { params: { all } }).then((r) => r.data)
export const getRoom = (id) => http.get(`/rooms/${id}`).then((r) => r.data)
export const getAvailableRooms = (params) => http.get('/rooms/available', { params }).then((r) => r.data)
export const createRoom = (data) => http.post('/rooms', data).then((r) => r.data)
export const updateRoom = (id, data) => http.put(`/rooms/${id}`, data).then((r) => r.data)
export const deleteRoom = (id) => http.delete(`/rooms/${id}`)
export const setRoomEquipment = (roomId, equipmentId, data) =>
  http.put(`/rooms/${roomId}/equipment/${equipmentId}`, data).then((r) => r.data)
export const removeRoomEquipment = (roomId, equipmentId) => http.delete(`/rooms/${roomId}/equipment/${equipmentId}`)

// ---- ציוד ----
export const getEquipment = () => http.get('/equipment').then((r) => r.data)
export const createEquipment = (data) => http.post('/equipment', data).then((r) => r.data)
export const updateEquipment = (id, data) => http.put(`/equipment/${id}`, data).then((r) => r.data)
export const deleteEquipment = (id) => http.delete(`/equipment/${id}`)

// ---- הזמנות ----
export const createReservation = (data) => http.post('/reservations', data).then((r) => r.data)
export const getMyReservations = () => http.get('/reservations/me').then((r) => r.data)
export const getAllReservations = () => http.get('/reservations').then((r) => r.data)
export const cancelReservation = (id) => http.patch(`/reservations/${id}/cancel`).then((r) => r.data)
