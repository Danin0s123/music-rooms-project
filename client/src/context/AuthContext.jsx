import { createContext, useContext, useState } from 'react'
import * as api from '../api/api.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => api.loadStoredAuth())

  async function login(email, password) {
    const user = await api.login(email, password)
    const next = { user, token: api.makeBasicToken(email, password) }
    api.storeAuth(next)
    setAuth(next)
    return user
  }

  function logout() {
    api.storeAuth(null)
    setAuth(null)
  }

  const value = {
    user: auth?.user ?? null,
    isLoggedIn: !!auth?.user,
    hasRole: (...roles) => !!auth?.user && roles.includes(auth.user.role),
    login,
    logout,
  }
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext)
}
