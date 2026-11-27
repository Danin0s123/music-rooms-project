import { createContext, useContext, useState } from 'react'
import * as api from '../api/api.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(sessionStorage.getItem('user')))

  async function login(email, password) {
    const u = await api.login(email, password)
    sessionStorage.setItem('token', api.makeToken(email, password))
    sessionStorage.setItem('user', JSON.stringify(u))
    setUser(u)
    return u
  }

  function logout() {
    sessionStorage.clear()
    setUser(null)
  }

  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => useContext(AuthContext)
