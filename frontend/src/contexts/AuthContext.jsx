import React, { createContext, useContext, useEffect, useState } from 'react'
import axios from 'axios'

const AuthCtx = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [accessToken, setAccessToken] = useState(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    axios.interceptors.request.use(config => {
      if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`
      return config
    })
  }, [accessToken])

  const loginWithGoogleIdToken = async (idToken) => {
    setLoading(true)
    try {
      const res = await axios.post('/api/auth/google', { idToken }, { withCredentials: true })
      setAccessToken(res.data.accessToken)
      setUser(res.data.user)
      return true
    } finally { setLoading(false) }
  }

  const refresh = async () => {
    const res = await axios.post('/api/auth/refresh', {}, { withCredentials: true })
    setAccessToken(res.data.accessToken)
  }

  const logout = async () => {
    await axios.post('/api/auth/logout', {}, { withCredentials: true })
    setUser(null); setAccessToken(null)
  }

  return (
    <AuthCtx.Provider value={{ user, accessToken, loading, loginWithGoogleIdToken, refresh, logout }}>
      {children}
    </AuthCtx.Provider>
  )
}

export const useAuth = () => useContext(AuthCtx)