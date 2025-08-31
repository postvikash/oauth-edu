import React, { useEffect, useRef } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../contexts/AuthContext'

export default function LoginPage() {
  const btnRef = useRef()
  const navigate = useNavigate()
  const { loginWithGoogleIdToken } = useAuth()

  useEffect(() => {
    /* global google */
    if (!window.google) return
    google.accounts.id.initialize({
      client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
      callback: async (resp) => {
        const ok = await loginWithGoogleIdToken(resp.credential)
        if (ok) navigate('/')
      }
    })
    google.accounts.id.renderButton(btnRef.current, { theme: 'filled_blue', size: 'large', width: 320 })
  }, [])

  return (
    <div style={{display:'grid',placeItems:'center',height:'100vh'}}>
      <div>
        <h2>Sign in to Edu Platform</h2>
        <div ref={btnRef} style={{marginTop: 16}} />
      </div>
    </div>
  )
}