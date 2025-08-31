import React, { useEffect, useState } from 'react'
import axios from 'axios'
import { useAuth } from '../../contexts/AuthContext'

export default function Dashboard() {
  const [data, setData] = useState(null)
  const { user, logout } = useAuth()

  useEffect(() => { (async () => {
    const res = await axios.get('/api/dashboard')
    setData(res.data)
  })() }, [])

  return (
    <div style={{padding: 24}}>
      <h2>Welcome, {user?.name}</h2>
      <pre>{JSON.stringify(data, null, 2)}</pre>
      <button onClick={logout}>Logout</button>
    </div>
  )
}