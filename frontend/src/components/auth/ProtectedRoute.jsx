import React, { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../contexts/AuthContext'
import axios from 'axios'

export default function ProtectedRoute({ children }) {
  const { user, accessToken, refresh } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    const ensure = async () => {
      if (!accessToken) {
        try { await refresh() } catch { navigate('/login') }
      }
    }
    ensure()
  }, [accessToken])

  if (!accessToken) return <div style={{padding:24}}>Loading…</div>
  return children
}