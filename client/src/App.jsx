import { Navigate, Route, Routes } from 'react-router-dom'
import NavBar from './components/NavBar.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import AvailableRoomsPage from './pages/AvailableRoomsPage.jsx'
import MyReservationsPage from './pages/MyReservationsPage.jsx'
import AdminRoomsPage from './pages/AdminRoomsPage.jsx'
import AdminEquipmentPage from './pages/AdminEquipmentPage.jsx'
import AdminReservationsPage from './pages/AdminReservationsPage.jsx'
import ForbiddenPage from './pages/ForbiddenPage.jsx'

export default function App() {
  return (
    <>
      <NavBar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to="/rooms" replace />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          {/* דרישות 1, 2, 5: צפייה בחדרים פנויים, סינון לפי ציוד והזמנה */}
          <Route path="/rooms" element={<AvailableRoomsPage />} />
          {/* דרישות 3, 4: ההזמנות שלי וביטול */}
          <Route
            path="/my-reservations"
            element={<ProtectedRoute><MyReservationsPage /></ProtectedRoute>}
          />
          <Route
            path="/admin/rooms"
            element={<ProtectedRoute roles={['ADMIN']}><AdminRoomsPage /></ProtectedRoute>}
          />
          <Route
            path="/admin/equipment"
            element={<ProtectedRoute roles={['ADMIN']}><AdminEquipmentPage /></ProtectedRoute>}
          />
          <Route
            path="/admin/reservations"
            element={<ProtectedRoute roles={['ADMIN']}><AdminReservationsPage /></ProtectedRoute>}
          />
          <Route path="/forbidden" element={<ForbiddenPage />} />
          <Route path="*" element={<Navigate to="/rooms" replace />} />
        </Routes>
      </main>
    </>
  )
}
